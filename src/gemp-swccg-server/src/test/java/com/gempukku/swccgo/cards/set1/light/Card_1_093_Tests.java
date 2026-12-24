package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Krayt Dragon Howl */
public class Card_1_093_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_93"); // Krayt Dragon Howl
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("corellian", "2_6"); // Corellian
                    put("dodonna", "1_10"); // General Dodonna
                    put("lando", "5_5"); // Lando Calrissian
                    put("red5", "2_71"); // Red 5
                    put("tibrin", "6_87"); // Tibrin
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("tieFighter", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KraytDragonHowlStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Krayt Dragon Howl", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Vader battles these Light Side characters at Marketplace. */
    private VirtualTableScenario GetBattleScenario(boolean darkInitiates, String... characters) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        for (var character : characters)
            scn.MoveCardsToLocation(site, scn.GetLSCard(character));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        if (darkInitiates) {
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.DSPass();
        }
        else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
        }
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return scn;
    }

    @Test
    public void KraytDragonHowlAddsOnePowerAndOneBattleDestinyIfObiWanIsDefendingABattleAlone() {
        var scn = GetBattleScenario(true, "obiwan");
        int power = scn.GetLSTotalPower();
        int destinies = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(power + 1, scn.GetLSTotalPower());
        assertEquals(destinies + 1, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void KraytDragonHowlAddsOnlyOneBattleDestinyForAnotherRebelDefendingABattleAlone() {
        for (var rebel : new String[]{"luke", "leia"}) {
            var scn = GetBattleScenario(true, rebel);
            int power = scn.GetLSTotalPower();
            int destinies = scn.GetLSBattleDestinyCount();
            scn.LSPlayCard(scn.GetLSCard("card"));
            scn.PassAllResponses();
            assertEquals(power, scn.GetLSTotalPower());
            assertEquals(destinies + 1, scn.GetLSBattleDestinyCount());
        }
    }

    private boolean MayPlay(boolean darkInitiates, String... characters) {
        var scn = GetBattleScenario(darkInitiates, characters);
        return scn.LSCardPlayAvailable(scn.GetLSCard("card"));
    }

    @Test
    public void KraytDragonHowlRequiresTheCharacterToBeDefending() {
        assertFalse(MayPlay(false, "obiwan"));
        assertFalse(MayPlay(false, "luke"));
    }

    @Test
    public void KraytDragonHowlRequiresTheCharacterToBeAlone() {
        assertFalse(MayPlay(true, "obiwan", "luke"));
        assertFalse(MayPlay(true, "luke", "corellian"));
    }

    @Test
    public void KraytDragonHowlRequiresARebelWithAbilityMoreThanTwo() {
        assertFalse(MayPlay(true, "dodonna"));
        assertFalse(MayPlay(true, "lando"));
    }

    @Test
    public void KraytDragonHowlRequiresASite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("red5"), scn.GetDSCard("tieFighter"));
        scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("tibrin"));
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
