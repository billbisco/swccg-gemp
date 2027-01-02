package com.gempukku.swccgo.sabacc;

import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.ai.sabacc.SabaccAi;
import com.gempukku.swccgo.ai.sabacc.SabaccHand;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * The cards that a sabacc Interrupt names as wild or clone cards are wild or clone cards at every dealer's table, for the
 * dealer and for the punter, in the engine, for the AI and on the page. The rules are written here once more, by the
 * titles on the cards. Cloud City: Casino, where Lando deals, takes the wild cards of whoever has no gambler there; at a
 * sabacc table everybody counts as a gambler.
 */
public class SabaccWildAndCloneCardsTests {
    private static final Set<String> LEADERS = Set.of("Princess Leia", "General Dodonna", "Grand Moff Tarkin");

    private static String expected(SabaccVariant variant, PhysicalCard card) {
        SwccgCardBlueprint blueprint = card.getBlueprint();
        String title = blueprint.getTitle();
        boolean location = blueprint.getCardCategory() == CardCategory.LOCATION;
        switch (variant) {
            case CLOUD_CITY:
                return Set.of("Lando Calrissian", "Weather Vane").contains(title) ? "wild" : location || "Ugnaught".equals(title) ? "clone" : "fixed";
            case DUNE_SEA:
                return title.startsWith("Sandcrawler: ") || Set.of("Magnetic Suction Tube", "Jawa Siesta", "Jawa Pack").contains(title) ? "wild"
                        : title.startsWith("Tatooine: ") || title.endsWith("Sandcrawler") || Set.of("Jawa Ion Gun", "Jawa Blaster", "Utinni!").contains(title) ? "clone" : "fixed";
            case JABBAS_PALACE:
                return title.endsWith(": Passenger Deck") || title.startsWith("Tatooine: Desert") ? "wild"
                        : blueprint.getCardTypes().contains(CardType.ALIEN) || title.startsWith("Jabba's Palace: ") || "Tatooine: Jabba's Palace".equals(title) ? "clone" : "fixed";
            default:
                return LEADERS.contains(title) ? "wild" : location || blueprint.getCardTypes().contains(CardType.DROID) ? "clone"
                        : blueprint.getCardCategory() == CardCategory.WEAPON ? "optionalWild" : "fixed";
        }
    }

    @Test
    public void everyNamedCardIsWildOrClonesForBothPlayersAtEveryTable() throws Exception {
        Map<String, JSONObject> dealers = SabaccCampaignContentTests.allDealers();
        List<String> wrong = new ArrayList<>();
        for (JSONObject dealer : dealers.values()) {
            String id = dealer.getString("id");
            for (JSONObject other : List.of(dealers.get("rkik"), dealers.get("iasa"), dealers.get("doallyn"), dealers.get("vedain"),
                    dealers.get("hollis"), dealers.get("felth"), dealers.get("lando-light"), dealers.get("lando-dark"))) {
                if (!other.getString("variant").equals(dealer.getString("variant")))
                    continue;
                Set<String> seen = new TreeSet<>();
                int[] held = {0};
                class Watch extends SabaccAi {
                    Watch() {
                        super(10);
                    }

                    @Override
                    public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
                        SwccgGame game = gameState.getGame();
                        SabaccVariant variant = game.getSabaccTable().getPlayedVariant();
                        // While a hand is on: the Casino's text counts only then
                        if (decision.getText().startsWith("Do you want to draw another"))
                            for (String player : List.of(SabaccTableTests.DEALER, SabaccTableTests.PUNTER)) {
                                List<PhysicalCard> cards = new ArrayList<>(gameState.getSabaccHand(player));
                                int inHand = cards.size();
                                cards.addAll(gameState.getReserveDeck(player));
                                SabaccHand read = SabaccHand.read(game, player, variant, true, cards);
                                for (int i = 0; i < cards.size(); i++) {
                                    PhysicalCard card = cards.get(i);
                                    String kind = expected(variant, card), what = player + " " + card.getBlueprint().getTitle() + " " + kind;
                                    if (!kind.equals(read.kindOf(i)))
                                        wrong.add(id + "/" + other.getString("id") + ": " + what + ", but " + read.kindOf(i));
                                    if (i < inHand) {
                                        // The engine gives plain cards their destiny at once, the others wait for a choice
                                        boolean plain = "fixed".equals(kind) && Objects.equals(card.getBlueprint().getDestiny(), card.getBlueprint().getAlternateDestiny());
                                        if (card.getZone() != Zone.SABACC_HAND || plain != card.getSabaccValue() >= 0)
                                            wrong.add(id + "/" + other.getString("id") + ": " + what + ", but the engine says " + card.getSabaccValue());
                                        if ("wild".equals(kind))
                                            held[0]++;
                                    }
                                    seen.add(what);
                                }
                            }
                        return super.decide(playerId, decision, gameState);
                    }
                }
                new SabaccTableTests.Table(dealer, other, new SabaccTableTests.Bank(1_000_000), new SabaccTableTests.Bot(1, 10), 25, true, true)
                        .withAi(SabaccTableTests.DEALER, new Watch()).withAi(SabaccTableTests.PUNTER, new Watch()).start().playOut();
                for (String player : List.of(SabaccTableTests.DEALER, SabaccTableTests.PUNTER))
                    assertTrue(id + ": " + player + "'s deck has a wild card", seen.stream().anyMatch(s -> s.startsWith(player) && s.endsWith(" wild")));
                assertTrue(id + ": somebody held one", held[0] > 0);
            }
        }
        assertEquals("wild and clone cards", List.of(), wrong.stream().distinct().toList());
    }

    /** The odds on the page: the dark Lando Calrissian in the punter's hand at the light Lando's table, as it was reported. */
    @Test
    public void darkLandoIsWildAtTheCasino() throws Exception {
        Map<String, JSONObject> dealers = SabaccCampaignContentTests.allDealers();
        int[] seen = {0};
        new SabaccTableTests.Table(dealers.get("lando-light"), dealers.get("lando-dark"), new SabaccTableTests.Bank(1_000_000), new SabaccTableTests.Bot(3, 10), 120, true, true)
                .withAi(SabaccTableTests.DEALER, new SabaccAi())
                .withAi(SabaccTableTests.PUNTER, new SabaccAi(10) {
                    @Override
                    public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
                        List<PhysicalCard> hand = new ArrayList<>(gameState.getSabaccHand(playerId));
                        if (decision.getText().startsWith("Do you want to draw another") && hand.stream().anyMatch(c -> "5_99".equals(c.getBlueprintId(true)))) {
                            SabaccHand read = SabaccHand.read(gameState.getGame(), playerId, SabaccVariant.CLOUD_CITY, true, hand);
                            assertTrue("1 to 6, and a clone may copy it: " + read.lowest() + " to " + read.highest(), read.highest() - read.lowest() >= 5);
                            seen[0]++;
                        }
                        if (decision.getText().startsWith("Choose wild card value"))
                            seen[0] += 1000;
                        return super.decide(playerId, decision, gameState);
                    }
                }).start().playOut();
        assertTrue("held and given a value: " + seen[0], seen[0] > 1000 && seen[0] % 1000 > 0);
    }
}
