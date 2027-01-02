package com.gempukku.swccgo.asteroid;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.asteroid.AsteroidEvent;
import com.gempukku.swccgo.logic.asteroid.AsteroidOption;
import com.gempukku.swccgo.logic.asteroid.AsteroidTable;
import com.gempukku.swccgo.logic.asteroid.AsteroidWeapon;
import com.gempukku.swccgo.logic.asteroid.DogfightCard;
import com.gempukku.swccgo.logic.asteroid.Dogfighter;
import com.gempukku.swccgo.logic.asteroid.ShownCard;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.processes.asteroid.AsteroidGameProcess;
import com.gempukku.swccgo.stakes.StakesView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What one viewer sees of an Asteroid Dogfight, as plain data for its page.
 *
 * <p>The ships, the field and what was played are open. A player's hand, what the player knows of the own deck and what the
 * player is being asked are shown only to them. Of the other deck everybody sees what everybody could remember: destinies
 * drawn, and where a card was put back face down.</p>
 */
public final class AsteroidView {
    private AsteroidView() {
    }

    /** The view for a viewer, or null if the game is not an asteroid dogfight. */
    public static Map<String, Object> build(SwccgGameMediator mediator, String viewer, SwccgCardBlueprintLibrary library) {
        AsteroidTable table = mediator.getAsteroidTable();
        if (table == null)
            return null;
        return mediator.readSabaccTable(() -> {
            Map<String, Object> view = build(mediator.getSwccgGame(), table, mediator.getAsteroidInfo(), viewer, mediator.getAwaitingDecision(viewer), library);
            view.put("private", mediator.isPrivate());
            // What a finished tutorial paid this player (#2001)
            view.put("reward", mediator.getCreditLine(viewer));
            return view;
        });
    }

    /** As above, from the parts: call it while the game stands still. */
    static Map<String, Object> build(SwccgGame game, AsteroidTable table, String info, String viewer, AwaitingDecision decision, SwccgCardBlueprintLibrary library) {
        Map<String, Object> view = new LinkedHashMap<>();
        Dogfighter viewers = table.getFighter(viewer);
        view.put("info", info != null ? JSON.parseObject(info) : Map.of());
        view.put("role", viewers != null ? "player" : "spectator");
        view.put("phase", game.isFinished() ? "finished" : table.getPhase());
        view.put("turn", table.getTurn());
        view.put("active", table.getActive() != null ? table.getActive().getSeat() : null);
        view.put("system", table.getSystem() != null ? card(ShownCard.of(table.getSystem())) : null);
        List<Map<String, Object>> sectors = new ArrayList<>();
        for (PhysicalCard sector : table.getSectors())
            sectors.add(card(ShownCard.of(sector)));
        view.put("sectors", sectors);
        view.put("mostSectors", AsteroidTable.MOST_SECTORS);
        view.put("sectorBonus", table.getSectorBonus());
        view.put("against", table.getAgainst());
        view.put("tutorial", table.isTutorial());
        view.put("finished", game.isFinished());
        view.put("winner", table.getWinner() != null ? table.getWinner() : game.isFinished() ? game.getWinner() : null);
        view.put("summary", table.getSummary());
        view.put("cause", table.getCause());
        // A dogfight that ended before its time: who left it
        if (game.isFinished() && table.getWinner() == null && game.getWinner() != null && table.getFighter(game.getWinner()) != null)
            view.put("left", table.getOther(table.getFighter(game.getWinner())).getSeat());
        view.put("stakes", StakesView.of(table.getStakes(), viewer));

        List<Dogfighter> fighters = new ArrayList<>(table.getFighters());
        if (viewers != null && fighters.get(0) != viewers)
            Collections.reverse(fighters);
        List<Map<String, Object>> sides = new ArrayList<>();
        for (Dogfighter fighter : fighters)
            sides.add(side(game, table, fighter, viewer, library));
        view.put("sides", sides);

        List<Map<String, Object>> events = new ArrayList<>();
        for (AsteroidEvent event : table.getEvents())
            events.add(event(event, viewer));
        view.put("events", events);

        if (viewers == null || decision == null || game.isFinished())
            return view;
        Map<String, Object> bet = StakesView.bet(table.getStakes(), viewer, decision);
        List<AsteroidOption> options = table.getOptions(viewer);
        if (bet != null)
            view.put("decision", bet);
        else if (options != null)
            view.put("decision", decision(decision, table.getAsk(viewer), options));
        return view;
    }

    private static Map<String, Object> decision(AwaitingDecision decision, String ask, List<AsteroidOption> options) {
        Map<String, Object> asked = new LinkedHashMap<>();
        asked.put("id", decision.getAwaitingDecisionId());
        asked.put("type", decision.getDecisionType().name());
        asked.put("text", decision.getText());
        asked.put("ask", ask);
        List<Map<String, Object>> shown = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            AsteroidOption option = options.get(i);
            Map<String, Object> o = new LinkedHashMap<>();
            o.put("index", i);
            o.put("kind", option.kind());
            o.put("action", option.action());
            o.put("label", option.label());
            o.put("detail", option.detail());
            o.put("cost", option.cost());
            o.put("card", card(option.card()));
            o.put("value", option.value());
            shown.add(o);
        }
        asked.put("options", shown);
        return asked;
    }

    /** A ship as its player chooses it: numbers, crew, weapon and abilities as printed. */
    public static Map<String, Object> ship(AsteroidShips.Entry ship, SwccgCardBlueprintLibrary library) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("id", ship.getId());
        s.put("name", ship.getName());
        s.put("pilot", ship.getPilotName());
        s.put("shipName", ship.getShipName());
        s.put("side", ship.getSide().name());
        s.put("ship", ship.getShip());
        s.put("pilots", ship.getPilots());
        s.put("maneuver", ship.getManeuver());
        s.put("hull", ship.getHull());
        s.put("power", ship.getPower());
        AsteroidWeapon weapon = ship.getWeapon();
        Map<String, Object> w = new LinkedHashMap<>();
        w.put("blueprintId", weapon.blueprintId());
        w.put("title", library.getSwccgoCardBlueprint(weapon.blueprintId()).getTitle());
        w.put("text", weapon.x() ? ship.getTraits().contains(Dogfighter.Trait.CHEAP_X) ? "adds 3 for 1 Force" : "adds 1 for each Force used, up to 3"
                : (weapon.force() == 0 ? "free to fire" : "1 Force to fire") + (weapon.bonus() > 0 ? ", adds " + weapon.bonus() : ""));
        s.put("weapon", w);
        s.put("abilities", ship.getAbilities());
        s.put("blurb", ship.getBlurb());
        s.put("note", ship.getNote());
        return s;
    }

    private static Map<String, Object> side(SwccgGame game, AsteroidTable table, Dogfighter fighter, String viewer, SwccgCardBlueprintLibrary library) {
        GameState gameState = game.getGameState();
        String seat = fighter.getSeat();
        boolean own = seat.equals(viewer);
        AsteroidShips.Entry sheet = AsteroidShips.get().byId(fighter.getId());
        Map<String, Object> s = sheet != null ? ship(sheet, library) : new LinkedHashMap<>();
        s.put("seat", seat);
        s.put("you", own);
        s.put("ai", fighter.isAi());
        s.put("hull", fighter.getHull());
        s.put("fullHull", fighter.getFullHull());
        s.put("maneuver", fighter.getManeuver());
        s.put("baseManeuver", fighter.getBaseManeuver());
        s.put("arrived", fighter.hasArrived());
        s.put("evasive", fighter.isEvasive());
        s.put("targeted", fighter.isTargeted());
        s.put("weaponBonus", table.getWeaponBonus(fighter));
        s.put("generation", table.getForceGeneration(fighter));
        List<Map<String, Object>> attached = new ArrayList<>();
        for (PhysicalCard card : new PhysicalCard[]{fighter.getTerminal(), fighter.getModifications(), fighter.getConcentration()})
            if (card != null)
                attached.add(card(ShownCard.of(card)));
        s.put("onTable", attached);
        s.put("slug", card(ShownCard.of(fighter.getSlug())));
        if (gameState == null)
            return s;
        s.put("force", gameState.getForcePile(seat).size());
        s.put("used", gameState.getUsedPile(seat).size());
        s.put("lost", gameState.getLostPile(seat).size());
        List<PhysicalCard> reserve = gameState.getReserveDeck(seat);
        s.put("reserve", reserve.size());
        List<PhysicalCard> order = new ArrayList<>(reserve);
        order.addAll(gameState.getUsedPile(seat));
        List<Map<String, Object>> tracked = new ArrayList<>();
        for (int i = 0; i < order.size(); i++)
            tracked.add(tracked(fighter, order.get(i), own, i >= reserve.size()));
        s.put("next", tracked);
        List<PhysicalCard> hand = gameState.getHand(seat);
        s.put("handCount", hand.size());
        if (!own)
            return s;
        List<Map<String, Object>> cards = new ArrayList<>();
        for (PhysicalCard card : hand) {
            Map<String, Object> c = card(ShownCard.of(card));
            DogfightCard what = DogfightCard.forBlueprint(card.getBlueprintId(true));
            c.put("text", what != null ? what.getText() : null);
            c.put("cost", what != null ? what.getForce() : 0);
            c.put("whyNot", table.getWhyNot(seat).get(card.getCardId()));
            cards.add(c);
        }
        s.put("hand", cards);
        return s;
    }

    /** A card of a pile as somebody who pays attention knows it: its destiny, or only that it was put back from hand. */
    private static Map<String, Object> tracked(Dogfighter fighter, PhysicalCard card, boolean own, boolean used) {
        Map<String, Object> t = new LinkedHashMap<>();
        boolean known = fighter.isKnown(card, !own);
        t.put("destiny", known ? AsteroidGameProcess.destiny(card) : null);
        t.put("sector", known && AsteroidGameProcess.isSector(card));
        t.put("title", known ? card.getBlueprint().getTitle() : null);
        t.put("blueprintId", known ? card.getBlueprintId(true) : null);
        t.put("returned", fighter.isReturned(card));
        // still on the Used Pile: it goes under the Reserve Deck at the end of the turn
        t.put("used", used);
        return t;
    }

    private static Map<String, Object> event(AsteroidEvent event, String viewer) {
        Map<String, Object> e = new LinkedHashMap<>();
        boolean hidden = event.isOnlyForSeat() && !viewer.equals(event.getSeat());
        e.put("id", event.getId());
        e.put("turn", event.getTurn());
        e.put("type", event.getType());
        e.put("seat", event.getSeat());
        e.put("sectorCount", event.getSectors());
        e.put("hull", event.getHull());
        e.put("force", event.getForce());
        if (event.getCard() != null && !hidden)
            e.put("card", card(event.getCard()));
        e.putAll(event.getExtra());
        e.put("text", hidden || !event.isOnlyForSeat() ? event.getText() : event.getOwnText());
        return e;
    }

    private static Map<String, Object> card(ShownCard card) {
        if (card == null)
            return null;
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("cardId", card.cardId());
        c.put("blueprintId", card.blueprintId());
        c.put("title", card.title());
        c.put("destiny", card.destiny());
        return c;
    }
}
