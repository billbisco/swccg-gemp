package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.cards.AbstractImmediateEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.actions.PlayCardAsAttachedAction;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PlayCardOption;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayCardAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.MoveCardAsRegularMoveEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployStackedCardToLocationEffect;
import com.gempukku.swccgo.logic.modifiers.HyperspeedModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: The Time For Our Attack Has Come (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * The starfighters must be piloted, the starship is any Nebulon-B Frigate or Mon Calamari ship, and you lose this card for the additional move.
 */
public class Card1108_020o extends AbstractImmediateEffect {
    public Card1108_020o() {
        this(ExpansionSet.VIRTUAL_ORIGINAL_SET_8);
    }

    /** For the Original Virtual printing, which prints the same text. */
    protected Card1108_020o(ExpansionSet expansionSet) {
        super(Side.LIGHT, 5, PlayCardZoneOption.ATTACHED, "The Time For Our Attack Has Come", Uniqueness.UNIQUE,
                expansionSet, Rarity.V);
        setVirtualSuffix(true);
        setLore("'With the Imperial Fleet spread throughout the galaxy in a vain effort to engage us, it is relatively unprotected.'");
        setGameText("If you just deployed or moved a second piloted Rebel starfighter to a system, you may immediately deploy one Nebulon-B Frigate or Mon Calamari ship there from under your Starting Effect and place this card on that ship. Ship is power and hyperspeed +2 and immune to attrition < 5. Lose Immediate Effect to make an additional regular move with this ship. [Immune to Control]");
        addIcons(Icon.DEATH_STAR_II);
        addImmuneToCardTitle(Title.Control);
        setTextState(new TextState("1108_20", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self,
                                                        PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.your(self), FLAGSHIP);
    }

    private PhysicalCard secondStarfighterDestination(String playerId, SwccgGame game, EffectResult result, PhysicalCard self) {
        PhysicalCard destination;
        int arrivals;
        if (TriggerConditions.justDeployedToLocation(game, result, playerId, YOUR_STARFIGHTER, Filters.system)) {
            PlayCardResult play = (PlayCardResult) result;
            destination = play.getToLocation();
            arrivals = Filters.and(Filters.in_play, YOUR_STARFIGHTER, Filters.at(destination))
                    .acceptsCount(game.getGameState(), game.getModifiersQuerying(), play.getPlayedCard());
        }
        else if (TriggerConditions.movedToLocationBy(game, result, playerId, YOUR_STARFIGHTER, Filters.system)) {
            MovedResult move = (MovedResult) result;
            destination = move.getMovedTo();
            arrivals = 0;
            for (PhysicalCard card : move.getMovedCards()) {
                arrivals += Filters.and(Filters.in_play, YOUR_STARFIGHTER, Filters.at(destination))
                        .acceptsCount(game.getGameState(), game.getModifiersQuerying(), card);
            }
        }
        else {
            return null;
        }
        int present = Filters.countActive(game, self, Filters.and(YOUR_STARFIGHTER, Filters.at(destination)));
        return present >= 2 && present - arrivals < 2 ? destination : null;
    }

    @Override
    protected List<PlayCardAction> getGameTextOptionalAfterActions(String playerId, SwccgGame game,
                                                                   EffectResult effectResult, PhysicalCard self,
                                                                   int gameTextSourceCardId) {
        PhysicalCard system = secondStarfighterDestination(playerId, game, effectResult, self);
        if (system == null)
            return null;

        List<PlayCardAction> actions = new LinkedList<>();
        boolean forFree = forceMayDeployForFree() || isCardTypeAlwaysPlayedForFree();
        for (PlayCardOption option : getPlayCardOptions(playerId, game)) {
            if (checkPlayRequirements(playerId, game, self, null, option, null)
                    && GameConditions.canUseForceToDeployCard(game, self, self, option, forFree, 0, false))
                actions.addAll(getDeployWithStarshipActions(playerId, game, self, option, system, forFree));
        }
        return actions;
    }





    /** The starship to deploy: [Death Star II], and a legal target for this Immediate Effect. */
    protected static Filter newStarship(PhysicalCard self) {
        return Filters.and(FLAGSHIP, Filters.canBeTargetedBy(self));
    }

    /** Deploys this Immediate Effect on the starship that the action's cost deployed to the system. */
    protected PlayCardAction deployOnNewStarship(String playerId, SwccgGame game, PhysicalCard self,
                                                 PlayCardOption option, PhysicalCard system,
                                                 boolean forFree, Filter deployedStarship) {
        Filter normalTarget = getValidDeployTargetFilter(playerId, game, self, self, option,
                forFree, 0, null, null, null, false, false);
        return new PlayCardAsAttachedAction(self, self, option,
                forFree, 0, null, self.getBlueprint().getDeployTargetSpotOverride(option.getId()),
                Filters.and(deployedStarship, Filters.in_play, Filters.at(system), normalTarget));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        Filter host = Filters.hasAttached(self);
        return Arrays.asList(new PowerModifier(self, host, 2), new HyperspeedModifier(self, host, 2),
                new ImmuneToAttritionLessThanModifier(self, host, 5));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(String playerId, SwccgGame game,
                                                                      PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId moveId = GameTextActionId.OVS__TIME_FOR_OUR_ATTACK__ADDITIONAL_MOVE;
        PhysicalCard host = self.getAttachedTo();
        if (host == null)
            return null;
        // this card is lost first, and its hyperspeed +2 with it
        int hyperspeed = (int) game.getModifiersQuerying().getHyperspeed(game.getGameState(), host) - 2;
        Filter destination = Filters.or(Filters.not(Filters.system), Filters.and(Filters.system, Filters.withinParsecsOf(host, hyperspeed)));
        if (!Filters.movableAsRegularMove(playerId, false, 0, true, destination).accepts(game, host))
            return null;
        TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, moveId);
        action.setText("Make attached starship move again");
        action.appendCost(new LoseCardFromTableEffect(action, self));
        action.appendEffect(new MoveCardAsRegularMoveEffect(action, playerId, host, false, true, destination));
        return Collections.singletonList(action);
    }

    private static final Filter YOUR_STARFIGHTER = Filters.and(Filters.Rebel_starfighter, Filters.piloted);
    private static final Filter FLAGSHIP = Filters.and(Filters.starship, Filters.or(ModelType.NEBULON_B_FRIGATE, ModelType.MODIFIED_NEBULON_B_FRIGATE, ModelType.MON_CALAMARI_STAR_CRUISER));

    
    protected List<PlayCardAction> getDeployWithStarshipActions(String playerId, SwccgGame game, PhysicalCard self,
                                                                PlayCardOption option, PhysicalCard system, boolean forFree) {
        PhysicalCard startingEffect = Filters.findFirstActive(game, self, Filters.and(Filters.your(self), Filters.Starting_Effect));
        if (startingEffect == null)
            return Collections.emptyList();

        final Collection<PhysicalCard> starships = Filters.filterStacked(game, Filters.and(newStarship(self), Filters.stackedOn(self, Filters.sameCardId(startingEffect)),
                Filters.deployableToLocation(self, Filters.sameCardId(system), false, 0)));
        if (starships.isEmpty())
            return Collections.emptyList();

        PlayCardAction action = deployOnNewStarship(playerId, game, self, option, system, forFree, new Filter() {
            
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard card) {
                return starships.contains(card);
            }
        });
        action.setText("Deploy with starship from under Starting Effect");
        action.appendPreTargetingCost(
                new DeployStackedCardToLocationEffect(action, startingEffect, newStarship(self), Filters.sameCardId(system)));
        return Collections.singletonList(action);
    }
}
