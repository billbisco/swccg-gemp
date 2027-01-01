package com.gempukku.swccgo.logic.story;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.AbstractActionProxy;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredRuleTriggerAction;
import com.gempukku.swccgo.logic.actions.TriggerAction;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.results.CaptureCharacterResult;
import com.gempukku.swccgo.logic.timing.rules.Rule;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * The rules a story campaign adds to a game ({@link StoryScenario}): help that arrives, a starship to take over, other
 * ways to win, and what people say. Everything else is SWCCG. All of it is off in any other game.
 */
public class StoryRules extends AbstractActionProxy implements Rule {
    private static StoryState storyOf(SwccgGame game) {
        StoryState story = game.getGameState() == null ? null : game.getGameState().getStory();
        return story != null && story.hasBegun() && game.getWinner() == null ? story : null;
    }

    // ---- at the start and the end of a turn

    @Override
    public List<TriggerAction> getRequiredAfterTriggers(SwccgGame game, EffectResult effectResult) {
        StoryState story = storyOf(game);
        if (story == null)
            return null;
        StoryScenario scenario = story.getScenario();
        GameState gameState = game.getGameState();
        String light = game.getLightPlayer(), dark = game.getDarkPlayer();
        List<TriggerAction> actions = new LinkedList<>();
        if (scenario.rescue != null && !story.isRescued() && TriggerConditions.isStartOfYourTurn(game, effectResult, light)) {
            int turn = gameState.getPlayersLatestTurnNumber(light);
            boolean weak = gameState.getPlayerLifeForce(light) * 2 <= story.getLightStart();
            if (turn >= scenario.rescue.lateTurn || turn >= scenario.rescue.earlyTurn && weak)
                actions.add(required("Help arrives", What.RESCUE));
        }
        if (scenario.reinforcement != null && !story.isReinforced() && TriggerConditions.isEndOfYourTurn(game, effectResult, dark)
                && gameState.getPlayersLatestTurnNumber(dark) >= scenario.reinforcement.endOfTurn)
            actions.add(required("Reinforcements arrive", What.REINFORCE));
        if (StoryScenario.CONTROL_AT_END_OF_TURN.equals(scenario.lightWins) && TriggerConditions.isEndOfEachTurn(game, effectResult)) {
            PhysicalCard site = site(game, scenario.lightWinsAt);
            if (site != null && Filters.controls(light).accepts(game, site))
                actions.add(required("The way is clear", What.WAY_CLEAR));
        }
        return actions;
    }

    /** What an action of the story does. By name and not as code, because a saved game holds the actions on offer. */
    enum What {
        RESCUE, REINFORCE, WAY_CLEAR, WITHDRAW, TAKE_SHIP;

        /** @param cardId the permanent id of the card that does it, if it matters who does */
        void happen(SwccgGame game, Integer cardId) {
            switch (this) {
                case RESCUE -> rescue(game);
                case REINFORCE -> reinforce(game);
                case WAY_CLEAR -> win(game, "the way is clear");
                case WITHDRAW -> end(game, game.getDarkPlayer(), StoryState.WITHDREW, "the crew got away");
                case TAKE_SHIP -> takeShip(game, cardId);
            }
        }
    }

    private TriggerAction required(String text, final What what) {
        RequiredRuleTriggerAction action = new RequiredRuleTriggerAction(this);
        action.setText(text);
        action.skipInitialMessageAndAnimation();
        action.appendEffect(new PassthruEffect(action) {
            @Override
            protected void doPlayEffect(SwccgGame game) {
                what.happen(game, null);
            }
        });
        return action;
    }

    private static void rescue(SwccgGame game) {
        StoryState story = game.getGameState().getStory();
        StoryScenario.Rescue rescue = story.getScenario().rescue;
        if (story.isRescued())
            return;
        story.rescued();
        PhysicalCard friend = takeFromDeck(game, game.getLightPlayer(), rescue.card);
        PhysicalCard site = site(game, rescue.site);
        if (friend != null && site != null) {
            game.getGameState().playCardToLocation(friend, site, friend.getOwner());
            game.getGameState().sendMessage(GameUtils.getCardLink(friend) + " deploys for free to " + GameUtils.getCardLink(site));
        }
        say(game, story.getScenario().lines.get("rescue"));
    }

    private static void reinforce(SwccgGame game) {
        StoryState story = game.getGameState().getStory();
        StoryScenario.Reinforcement more = story.getScenario().reinforcement;
        story.reinforced();
        PhysicalCard site = site(game, more.site);
        PhysicalCard card = site == null ? null : takeFromDeck(game, game.getDarkPlayer(), more.card);
        if (card != null) {
            game.getGameState().playCardToLocation(card, site, card.getOwner());
            game.getGameState().sendMessage(GameUtils.getCardLink(card) + " deploys for free to " + GameUtils.getCardLink(site));
            say(game, story.getScenario().lines.get("reinforcement"));
        }
    }

    /** Takes a card out of the player's hand or piles, wherever it is; null if it is none of those places. */
    private static PhysicalCard takeFromDeck(SwccgGame game, String playerId, String blueprintId) {
        GameState gameState = game.getGameState();
        List<PhysicalCard> reserveDeck = gameState.getReserveDeck(playerId);
        for (List<PhysicalCard> pile : List.of(gameState.getHand(playerId), reserveDeck, gameState.getForcePile(playerId),
                gameState.getUsedPile(playerId), gameState.getLostPile(playerId))) {
            for (PhysicalCard card : new ArrayList<>(pile)) {
                if (!blueprintId.equals(card.getBlueprintId(true)))
                    continue;
                gameState.removeCardFromZone(card);
                if (pile == reserveDeck)
                    gameState.shuffleReserveDeck(playerId);
                return card;
            }
        }
        return null;
    }

    // ---- what the Light Side player may do

    /** The story's own actions of this player now. */
    public static List<Action> getTopLevelActions(SwccgGame game, final String playerId) {
        StoryState story = storyOf(game);
        if (story == null || !playerId.equals(game.getLightPlayer()) || !playerId.equals(game.getGameState().getCurrentPlayerId())
                || game.getGameState().isDuringBattle() || game.getGameState().isDuringAttack())
            return Collections.emptyList();
        StoryScenario scenario = story.getScenario();
        Phase phase = game.getGameState().getCurrentPhase();
        List<Action> actions = new LinkedList<>();
        if (scenario.rescue != null && scenario.rescue.withdraw && story.isRescued() && phase == Phase.MOVE) {
            PhysicalCard friend = Filters.findFirstActive(game, null, Filters.and(Filters.owner(playerId), blueprint(scenario.rescue.card)));
            PhysicalCard shownOn = friend != null ? friend : site(game, scenario.rescue.site);
            if (shownOn != null)
                actions.add(new StoryAction(shownOn, playerId, "Withdraw with " + (friend != null ? friend.getTitle() : "your friend"), What.WITHDRAW, null));
        }
        if (scenario.ship != null && !story.isShipTaken() && phase == Phase.CONTROL) {
            PhysicalCard site = site(game, scenario.ship.site);
            PhysicalCard ship = game.findCardByPermanentId(story.getShip());
            if (site != null && ship != null && Filters.controls(playerId).accepts(game, site)) {
                for (PhysicalCard pilot : Filters.filterActive(game, null, Filters.and(Filters.owner(playerId), Filters.pilot, Filters.present(site))))
                    actions.add(new StoryAction(pilot, playerId, "Take over " + ship.getTitle(), What.TAKE_SHIP, pilot.getPermanentCardId()));
            }
        }
        return actions;
    }

    private static Filter blueprint(final String blueprintId) {
        return new Filter() {
            @Override
            public boolean accepts(GameState gameState, com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return blueprintId.equals(physicalCard.getBlueprintId(true));
            }
        };
    }

    private static void takeShip(SwccgGame game, Integer pilotId) {
        GameState gameState = game.getGameState();
        StoryState story = gameState.getStory();
        PhysicalCard ship = game.findCardByPermanentId(story.getShip());
        PhysicalCard pilot = game.findCardByPermanentId(pilotId);
        PhysicalCard site = site(game, story.getScenario().ship.site);
        gameState.removeCardFromZone(ship);
        ship.stackOn(null, false, false);
        ship.setOwner(game.getLightPlayer());
        gameState.playCardToLocation(ship, site, ship.getOwner());
        gameState.moveCardToAttachedInPilotCapacitySlot(pilot, ship);
        story.shipTaken();
        gameState.sendMessage(GameUtils.getCardLink(pilot) + " takes over " + GameUtils.getCardLink(ship) + " for free");
        say(game, story.getScenario().lines.get("takeover"));
    }

    // ---- what is looked at after every step

    /** Called for everything that happens in a game. */
    public static void happened(SwccgGame game, EffectResult effectResult) {
        StoryState story = storyOf(game);
        if (story == null)
            return;
        if (effectResult.getType() == EffectResult.Type.CAPTURED) {
            PhysicalCard captive = ((CaptureCharacterResult) effectResult).getCapturedCard();
            if (captive != null && game.getLightPlayer().equals(captive.getOwner()))
                story.getCaptured().add(captive.getBlueprintId(true));
        } else if (effectResult.getType() == EffectResult.Type.BATTLE_INITIATED) {
            for (StoryScenario.Banter banter : story.getScenario().banter)
                if (banter.battle && inBattle(game, banter.together) && story.say(banter.id))
                    say(game, banter.lines);
        }
    }

    /** Called when nothing is going on (no action in progress): somebody may have won, or has something to say. */
    public static void afterStep(SwccgGame game) {
        StoryState story = storyOf(game);
        if (story == null)
            return;
        StoryScenario scenario = story.getScenario();
        for (StoryScenario.Banter banter : scenario.banter)
            if (!banter.battle && together(game, story, banter) && story.say(banter.id))
                say(game, banter.lines);
        if (StoryScenario.CLEAR_TABLE.equals(scenario.lightWins) && darkCharacters(game, null).isEmpty())
            win(game, "no enemy is left");
        else if (StoryScenario.CLEAR_SITE.equals(scenario.lightWins) && darkCharacters(game, site(game, scenario.lightWinsAt)).isEmpty())
            win(game, "no enemy is left here");
        else if (scenario.ship != null && story.isShipTaken() && hasEscaped(game, story))
            win(game, "the ship got away");
    }

    private static Collection<PhysicalCard> darkCharacters(SwccgGame game, PhysicalCard site) {
        Filter theirs = Filters.and(Filters.owner(game.getDarkPlayer()), Filters.character);
        return Filters.filterAllOnTable(game, site == null ? theirs : Filters.and(theirs, Filters.at(site)));
    }

    private static boolean hasEscaped(SwccgGame game, StoryState story) {
        PhysicalCard ship = game.findCardByPermanentId(story.getShip());
        PhysicalCard goal = site(game, story.getScenario().ship.goal);
        return goal != null && ship.getZone() != null && ship.getZone().isInPlay() && Filters.at(goal).accepts(game, ship)
                && !Filters.filterActive(game, null, Filters.and(Filters.owner(game.getLightPlayer()), Filters.pilot, Filters.piloting(ship))).isEmpty();
    }

    private static boolean together(SwccgGame game, StoryState story, StoryScenario.Banter banter) {
        if (banter.ship && !story.isShipTaken())
            return false;
        for (PhysicalCard first : Filters.filterActive(game, null, Filters.title(banter.together.get(0)))) {
            PhysicalCard place = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), first);
            if (place == null || banter.at != null && !banter.at.equals(place.getTitle()))
                continue;
            boolean all = !banter.ship || Filters.at(place).accepts(game, game.findCardByPermanentId(story.getShip()));
            for (String title : banter.together)
                all &= !Filters.filterActive(game, null, Filters.and(Filters.title(title), Filters.at(place))).isEmpty();
            if (all)
                return true;
        }
        return false;
    }

    private static boolean inBattle(SwccgGame game, List<String> titles) {
        for (String title : titles)
            if (Filters.filterActive(game, null, Filters.and(Filters.title(title), Filters.participatingInBattle)).isEmpty())
                return false;
        return true;
    }

    private static void win(SwccgGame game, String reason) {
        end(game, game.getLightPlayer(), StoryState.WON, reason);
    }

    private static void end(SwccgGame game, String winner, String outcome, String reason) {
        if (game.getWinner() != null)
            return;
        game.getGameState().getStory().setOutcome(outcome);
        game.endStoryGame(winner, reason);
    }

    // ---- shared

    /** The location at this place now: the one that is on top if it was converted. Null if there is none. */
    public static PhysicalCard site(SwccgGame game, int place) {
        PhysicalCard first = game.findCardByPermanentId(game.getGameState().getStory().getSites().get(place));
        if (first == null)
            return null;
        if (first.getZone() == Zone.LOCATIONS)
            return first;
        return Filters.findFirstFromTopLocationsOnTable(game, Filters.title(first.getTitle()));
    }

    /** Lines show in the game's log, and the story's page shows them beside the table as well. The text is ready for HTML. */
    static void say(SwccgGame game, List<StoryScenario.Line> lines) {
        if (lines == null)
            return;
        for (StoryScenario.Line line : lines)
            game.getGameState().sendMessage("<span class='storyLine'><b class='storySpeaker'>" + line.speaker + ":</b> <span class='storyText'>" + line.text + "</span></span>");
    }

    static boolean isLight(String side) {
        return !StoryScenario.DARK.equals(side);
    }

    static String playerOf(SwccgGame game, String side) {
        return game.getPlayer(isLight(side) ? Side.LIGHT : Side.DARK);
    }
}
