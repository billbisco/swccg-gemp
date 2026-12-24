package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_073B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leslomy", "1230_73");
                    put("cantina", "1_128");
                    put("eisley", "1_133");
                    put("jawacamp", "1_131");
                    put("bay94", "1_129");
                    put("bay327", "1_124");
                    put("yavinbay", "1_136");
                    put("audience", "6_81");
                    put("shuda", "6_54");
                    put("madak", "1108_7");
                    put("mig", "1108_25");
                    put("other", "1_45");
                    put("xwing", "1_147");
                    put("trooper", "1_28");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leslomy").getBlueprint();
        assertEquals("Leslomy Tacema", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leslomy");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, card);
        assertTrue(card.getZone() == Zone.AT_LOCATION || card.getZone() == Zone.ATTACHED);
    }

    @Test
    public void LeslomyTacemaAddsThreeToPowerOfAnythingShePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"));
        int before = scn.GetPower(scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("leslomy"));
        assertEquals(before + 3, scn.GetPower(scn.GetLSCard("xwing")));
    }

    private int PowerAt(String site) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard(site));
        scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard("leslomy"));
        return scn.GetPower(scn.GetLSCard("leslomy"));
    }

    @Test
    public void LeslomyTacemaIsPowerPlusTwoOnlyAtCantinaMosEisleyOrDockingBay() {
        // Your aliens at Cantina are power +1
        assertEquals(1 + 2 + 1, PowerAt("cantina"));
        assertEquals(3, PowerAt("eisley"));
        assertEquals(3, PowerAt("bay94"));
        assertEquals(3, PowerAt("bay327"));
        assertEquals(1, PowerAt("jawacamp"));
    }

    /** Force used by a Rebel Trooper for docking bay transit. */
    private int TransitCost(String leslomyAt, String from, String to) {
        var scn = GetScenario();
        scn.StartGame();
        for (String site : new String[]{"bay94", "bay327", "yavinbay", "cantina"})
            scn.MoveLocationToTable(scn.GetLSCard(site));
        scn.MoveCardsToLocation(scn.GetLSCard(leslomyAt), scn.GetLSCard("leslomy"));
        scn.MoveCardsToLocation(scn.GetLSCard(from), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSActivateForceCheat(4);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard(from), "ransit");
        scn.LSChooseCard(scn.GetLSCard(to));
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard(to), scn.GetLSCard("trooper"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void LeslomyTacemaMakesYourTransitToAndFromTatooineFreeWhileOnTatooine() {
        assertEquals(0, TransitCost("cantina", "bay94", "bay327"));
        assertEquals(0, TransitCost("cantina", "bay327", "bay94"));
        assertEquals(1, TransitCost("cantina", "bay327", "yavinbay"));
        assertEquals(1, TransitCost("yavinbay", "bay94", "bay327"));
        assertEquals(1, TransitCost("yavinbay", "bay327", "bay94"));
    }

    @Test
    public void LeslomyTacemaDeploysBoShudaEllorrsMadakOrYerkaMigOncePerDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("audience"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leslomy"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("shuda"), scn.GetLSCard("madak"), scn.GetLSCard("mig"), scn.GetLSCard("other"));
        scn.LSUseCardAction(scn.GetLSCard("leslomy"), "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("shuda")));
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("mig")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("other")));
        scn.LSChooseCard(scn.GetLSCard("madak"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("madak"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("leslomy")));
    }
}
