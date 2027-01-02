package com.gempukku.swccgo.odds;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.asteroid.ShownCard;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.odds.OddsCard;
import com.gempukku.swccgo.logic.odds.OddsEvent;
import com.gempukku.swccgo.logic.odds.OddsOption;
import com.gempukku.swccgo.logic.odds.OddsPiece;
import com.gempukku.swccgo.logic.odds.OddsSide;
import com.gempukku.swccgo.logic.odds.OddsTable;
import com.gempukku.swccgo.logic.timing.processes.odds.OddsGameProcess;
import com.gempukku.swccgo.stakes.StakesView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What one viewer sees of a game of Never Tell Me The Odds, as plain data for its page.
 *
 * <p>The table, both totals and what was played are open. A player's hand and what the player is being asked are shown
 * only to them, and so is the rough warning about the insert in their own Reserve Deck. Nobody is told where an insert
 * is.</p>
 */
public final class OddsView {
    private OddsView() {
    }

    /** The view for a viewer, or null if the game is not Never Tell Me The Odds. */
    public static Map<String, Object> build(SwccgGameMediator mediator, String viewer) {
        OddsTable table = mediator.getOddsTable();
        if (table == null)
            return null;
        return mediator.readSabaccTable(() -> {
            Map<String, Object> view = build(mediator.getSwccgGame(), table, mediator.getOddsInfo(), viewer, mediator.getAwaitingDecision(viewer));
            // What a finished tutorial paid this player (#2001)
            view.put("reward", mediator.getCreditLine(viewer));
            return view;
        });
    }

    /** As above, from the parts: call it while the game stands still. */
    static Map<String, Object> build(SwccgGame game, OddsTable table, String info, String viewer, AwaitingDecision decision) {
        Map<String, Object> view = new LinkedHashMap<>();
        OddsSide viewers = table.getSide(viewer);
        view.put("info", info != null ? JSON.parseObject(info) : Map.of());
        view.put("role", viewers != null ? "player" : "spectator");
        view.put("phase", game.isFinished() ? "finished" : table.getPhase());
        view.put("turn", table.getTurn());
        view.put("mostTurns", table.getMostTurns());
        view.put("active", table.getActive() != null ? table.getActive().getSeat() : null);
        view.put("tutorial", table.isTutorial());
        view.put("finished", game.isFinished());
        view.put("winner", table.getWinner() != null ? table.getWinner() : game.isFinished() ? game.getWinner() : null);
        view.put("summary", table.getSummary());
        view.put("cause", table.getCause());
        // A game that ended before its time: who left it
        if (game.isFinished() && table.getWinner() == null && game.getWinner() != null && table.getSide(game.getWinner()) != null)
            view.put("left", table.getOther(table.getSide(game.getWinner())).getSeat());
        view.put("stakes", StakesView.of(table.getStakes(), viewer));
        view.put("drainCost", table.getDrainCost());

        List<OddsSide> sides = new ArrayList<>(table.getSides());
        if (viewers != null && sides.get(0) != viewers)
            Collections.reverse(sides);
        List<Map<String, Object>> sites = new ArrayList<>();
        for (int site = 0; site < OddsTable.SITES; site++) {
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("name", OddsTable.SITE_NAMES[site]);
            s.put("card", card(ShownCard.of(table.getSite(site))));
            s.put("light", OddsTable.ICONS[site][0]);
            s.put("dark", OddsTable.ICONS[site][1]);
            OddsSide holder = table.controls(sides.get(0), site) ? sides.get(0) : table.controls(sides.get(1), site) ? sides.get(1) : null;
            s.put("controls", holder != null ? holder.getSeat() : null);
            s.put("drain", holder != null ? table.getDrain(holder, site) : 0);
            s.put("drained", table.hasDrained(site));
            List<Map<String, Object>> mines = new ArrayList<>();
            for (OddsTable.Mine mine : table.getMines())
                if (mine.site() == site) {
                    Map<String, Object> m = card(ShownCard.of(mine.card()));
                    m.put("owner", mine.owner().getSeat());
                    mines.add(m);
                }
            s.put("mines", mines);
            sites.add(s);
        }
        view.put("sites", sites);
        List<Map<String, Object>> shown = new ArrayList<>();
        for (OddsSide side : sides)
            shown.add(side(game, table, side, viewer));
        view.put("sides", shown);

        List<Map<String, Object>> events = new ArrayList<>();
        for (OddsEvent event : table.getEvents())
            events.add(event(event));
        view.put("events", events);

        if (viewers == null || decision == null || game.isFinished())
            return view;
        Map<String, Object> bet = StakesView.bet(table.getStakes(), viewer, decision);
        List<OddsOption> options = table.getOptions(viewer);
        if (bet != null)
            view.put("decision", bet);
        else if (options != null)
            view.put("decision", decision(decision, table.getAsk(viewer), options));
        return view;
    }

    private static Map<String, Object> decision(AwaitingDecision decision, String ask, List<OddsOption> options) {
        Map<String, Object> asked = new LinkedHashMap<>();
        asked.put("id", decision.getAwaitingDecisionId());
        asked.put("type", decision.getDecisionType().name());
        asked.put("text", decision.getText());
        asked.put("ask", ask);
        List<Map<String, Object>> shown = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            OddsOption option = options.get(i);
            Map<String, Object> o = new LinkedHashMap<>();
            o.put("index", i);
            o.put("kind", option.kind());
            o.put("action", option.action());
            o.put("label", option.label());
            o.put("detail", option.detail());
            o.put("cost", option.cost());
            o.put("card", card(option.card()));
            o.put("value", option.value());
            o.put("site", option.site());
            o.put("target", option.target());
            o.put("by", option.by());
            shown.add(o);
        }
        asked.put("options", shown);
        return asked;
    }

    private static Map<String, Object> side(SwccgGame game, OddsTable table, OddsSide side, String viewer) {
        GameState gameState = game.getGameState();
        String seat = side.getSeat();
        boolean own = seat.equals(viewer);
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("seat", seat);
        s.put("you", own);
        s.put("ai", side.isAi());
        s.put("side", side.getSide().name());
        s.put("name", side.getName());
        s.put("generation", table.getForceGeneration(side));
        s.put("total", side.getTotal());
        s.put("atStake", table.getAtStake(side));
        s.put("plan", side.getPlan() != null ? card(ShownCard.of(side.getPlan())) : null);
        // Everybody saw an insert go into a deck; only how near it is stays with the deck's player
        s.put("ticking", side.getTicking() != null);
        List<Integer> counted = new ArrayList<>();
        for (OddsPiece piece : side.getCounted())
            counted.add(piece.getCard().getCardId());
        List<Map<String, Object>> pieces = new ArrayList<>();
        for (OddsPiece piece : side.getPieces()) {
            Map<String, Object> p = card(ShownCard.of(piece.getCard()));
            p.put("site", piece.getSite());
            p.put("missing", piece.isMissing());
            p.put("number", piece.getDestiny());
            p.put("ability", piece.getAbility());
            p.put("droid", piece.isDroid());
            p.put("warrior", piece.isWarrior());
            p.put("scout", piece.isScout());
            p.put("counts", counted.contains(piece.getCard().getCardId()));
            p.put("weapon", piece.getWeapon() != null ? card(ShownCard.of(piece.getWeapon())) : null);
            p.put("trap", piece.getTrap() != null ? card(ShownCard.of(piece.getTrap())) : null);
            p.put("text", text(piece.getCard().getBlueprint(), null));
            pieces.add(p);
        }
        s.put("pieces", pieces);
        if (gameState == null)
            return s;
        s.put("life", gameState.getPlayerLifeForce(seat));
        s.put("force", gameState.getForcePile(seat).size());
        s.put("used", gameState.getUsedPile(seat).size());
        s.put("lost", gameState.getLostPile(seat).size());
        s.put("reserve", gameState.getReserveDeckSize(seat));
        s.put("lostToDrains", table.getLost(seat, "drain"));
        s.put("lostToInserts", table.getLost(seat, "insert"));
        List<PhysicalCard> hand = gameState.getHand(seat);
        s.put("handCount", hand.size());
        // Everybody can work the odds out: an insert in this deck is in one of this many places. Never which.
        s.put("places", OddsTable.places(gameState, seat));
        if (!own)
            return s;
        List<Map<String, Object>> cards = new ArrayList<>();
        for (PhysicalCard card : hand) {
            Map<String, Object> c = card(ShownCard.of(card));
            OddsCard what = OddsCard.forBlueprint(card.getBlueprintId(true));
            c.put("text", text(card.getBlueprint(), what));
            c.put("kind", what != null ? what.getKind().name() : "CHARACTER");
            c.put("cost", what != null ? what.getDeploy() : OddsPiece.deployCost(card));
            if (what == null) {
                c.put("number", OddsPiece.destiny(card));
                c.put("ability", OddsPiece.ability(card));
                c.put("droid", OddsPiece.isDroid(card));
            }
            c.put("whyNot", OddsGameProcess.whyNot(table, gameState, side, card));
            cards.add(c);
        }
        s.put("hand", cards);
        return s;
    }

    /** What a card does here, in words for players: the card's own line, or for a character what its numbers mean. */
    public static String text(SwccgCardBlueprint blueprint, OddsCard what) {
        if (what != null)
            return what.getText();
        if (blueprint.getDestiny() == null || blueprint.getDeployCost() == null)
            return null;
        int number = Math.max(Math.round(blueprint.getDestiny()), blueprint.getAlternateDestiny() != null ? Math.round(blueprint.getAlternateDestiny()) : 0);
        String name = blueprint.getTitle();
        if (blueprint.isCardType(CardType.DROID))
            return "Destiny number " + number + ". A droid: no ability, so no presence, no Force drain, and a weapon always hits it."
                    + (name.startsWith("LIN-") ? " A mining droid: your Timer Mine goes at its site, and for 1 Force in your turn it defuses their mine there." : "")
                    + (name.equals("Artoo") || name.startsWith("R2-D2") ? " Artoo and R2-D2 are the same droid: one of them on table." : "");
        int ability = blueprint.getAbility() != null ? Math.round(blueprint.getAbility()) : 0;
        String id = blueprint.getTitle();
        return "Destiny number " + number + ". Ability " + ability + ": presence, so it can Force drain and stop a drain."
                + (blueprint.hasIcon(Icon.WARRIOR) ? blueprint.hasKeyword(Keyword.SCOUT) ? " A scout and warrior: may carry any weapon." : " A warrior: may carry a weapon, but not the A280." : "")
                + (id.equals("Corporal Janse") || id.equals("Lieutenant Greeve") ? " Adds 1 to the destiny of a weapon he fires." : "")
                + (id.equals("Han Solo") ? " Adds 1 when he fires with Sorry About The Mess." : "")
                + (id.equals("Luke Skywalker, Jedi Knight") ? " Deploys for 3 less on Endor." : "")
                + (id.equals("Emperor Palpatine") ? " Never deploys or moves to a site where they have presence." : "");
    }

    private static Map<String, Object> event(OddsEvent event) {
        Map<String, Object> e = new LinkedHashMap<>();
        e.put("id", event.getId());
        e.put("turn", event.getTurn());
        e.put("type", event.getType());
        e.put("seat", event.getSeat());
        e.put("life", event.getLife());
        e.put("force", event.getForce());
        e.put("totals", event.getTotals());
        if (event.getCard() != null)
            e.put("card", card(event.getCard()));
        for (Map.Entry<String, Object> extra : event.getExtra().entrySet())
            e.put(extra.getKey(), extra.getValue() instanceof ShownCard shown ? card(shown) : extra.getValue());
        e.put("text", event.getText());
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
