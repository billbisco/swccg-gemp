package com.gempukku.swccgo.cards.set1115.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_052_Tests {
    private static final StartingSetup OutsideDeck = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("shield1", "13_51");
                put("shield2", "13_52");
                put("shield3", "13_54");
                put("shield4", "13_61");
                put("shield5", "13_63");
                put("shield6", "13_66");
                put("shield7", "13_68");
                put("shield8", "13_72");
                put("shield9", "13_78");
                put("shield10", "13_81");
                put("shield11", "13_84");
                put("restrictedAccess", "1111_28");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) { }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "1115_52");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                OutsideDeck,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void KnowledgeAndDefenseVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("card").getBlueprint();
        assertEquals("Knowledge And Defense", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, bp.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    private static final String PLAY = "Play a Defensive Shield or Restricted Access";

    /** Deploys the Starting Effect from hand and stacks its 12 cards. */
    private VirtualTableScenario withTwelveCardsUnderIt() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(card);
        for (int i = 1; i <= 11; i++) {
            scn.StackCardsFaceDownOn(card, scn.GetDSCard("shield" + i));
        }
        scn.StackCardsFaceDownOn(card, scn.GetDSCard("restrictedAccess"));
        return scn;
    }

    private void play(VirtualTableScenario scn, String name) {
        scn.DSUseCardAction(scn.GetDSCard("card"), PLAY);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard(name)));
        scn.DSChooseCard(scn.GetDSCard(name));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard(name));
        scn.LSPass();
    }

    @Test
    public void KnowledgeAndDefenseVPlaysThreeCardsFromUnderItPerGameIncludingRestrictedAccessOutsideDeployPhase() {
        var scn = withTwelveCardsUnderIt();
        scn.SkipToDSTurn(Phase.CONTROL);
        play(scn, "shield1");
        play(scn, "restrictedAccess");
        play(scn, "shield2");
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), PLAY));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), PLAY));
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), scn.GetDSCard("shield3")));
    }

    private VirtualTableScenario GetSearchScenario() {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("farmer1", "7_33");
                    put("farmer2", "7_33");
                    put("farmer3", "7_33");
                    put("vaporator1", "1_41");
                    put("vaporator2", "1_41");
                    put("vaporator3", "1_41");
                    put("wedge", "2_23");
                    put("slip", "2_47");
                }},
                new HashMap<>() {{
                    put("card", "1115_52");
                    put("drazin", "8_96");
                    put("delivery", "5_123");
                    put("bewil", "5_92");
                    put("gate", "2_113");
                    put("battleplan", "9_137");
                    put("officer", "1_178");
                    put("support", "3_136");
                    put("trooper", "1_194");
                    put("bays", "8_126");
                    put("bay", "1_291");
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
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("farmer1"), scn.GetLSCard("farmer2"),
                scn.GetLSCard("farmer3"), scn.GetLSCard("wedge"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("drazin"), scn.GetDSCard("bewil"));
        scn.MoveCardsToDSHand(scn.GetDSCard("battleplan"), scn.GetDSCard("support"), scn.GetDSCard("delivery"), scn.GetDSCard("gate"),
                scn.GetDSCard("officer"), scn.GetDSCard("trooper"), scn.GetDSCard("bay"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bays"));
        scn.MoveCardsToLSHand(scn.GetLSCard("vaporator1"), scn.GetLSCard("vaporator2"), scn.GetLSCard("vaporator3"),
                scn.GetLSCard("slip"));
        return scn;
    }

    private static final String TAKE = "Take card into hand from Reserve Deck";

    private void lightControlPhase(VirtualTableScenario scn) {
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
    }

    private void darkControlPhase(VirtualTableScenario scn) {
        scn.SkipToDSTurn();
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
    }

    /** Light takes the card into hand and Dark passes. Returns the Force used. */
    private int lightTakes(VirtualTableScenario scn, String source, String found) {
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard(found));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard(source), TAKE);
        scn.PassAllResponsesUntil("Choose card");
        int used = force - scn.GetLSForcePileCount();
        scn.LSChooseCard(scn.GetLSCard(found));
        scn.PassAllResponses();
        assertInZone(Zone.HAND, scn.GetLSCard(found));
        assertEquals(force - used, scn.GetLSForcePileCount());
        scn.DSPass();
        return used;
    }

    /** Dark takes the card into hand and Light passes. Returns the Force used. */
    private int darkTakes(VirtualTableScenario scn, String source, String found) {
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard(found));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard(source), TAKE);
        scn.PassAllResponsesUntil("Choose card");
        int used = force - scn.GetDSForcePileCount();
        scn.DSChooseCard(scn.GetDSCard(found));
        scn.PassAllResponses();
        assertInZone(Zone.HAND, scn.GetDSCard(found));
        assertEquals(force - used, scn.GetDSForcePileCount());
        scn.LSPass();
        return used;
    }

    private VirtualTableScenario knowledgeOnTable() {
        var scn = GetSearchScenario();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void KnowledgeAndDefenseVFirstFreeUploadPerGameIsFreeAndSecondCosts1Force() {
        var scn = knowledgeOnTable();
        darkControlPhase(scn);
        assertEquals(0, darkTakes(scn, "drazin", "delivery"));
        assertEquals(1, darkTakes(scn, "bewil", "gate"));
    }

    @Test
    public void KnowledgeAndDefenseVFreeInterruptUploadIsCharged() {
        var scn = knowledgeOnTable();
        darkControlPhase(scn);
        assertEquals(0, darkTakes(scn, "drazin", "delivery"));
        assertEquals(1, darkTakes(scn, "battleplan", "officer"));
    }

    @Test
    public void KnowledgeAndDefenseVFreeDownloadIsCharged() {
        var scn = knowledgeOnTable();
        darkControlPhase(scn);
        assertEquals(0, darkTakes(scn, "drazin", "delivery"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("bay"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("bays"), "Deploy docking bay from Reserve Deck");
        scn.PassAllResponsesUntil("Choose card");
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.DSChooseCard(scn.GetDSCard("bay"));
    }

    @Test
    public void KnowledgeAndDefenseVWithoutForceFreeSearchesAreNotAllowedButOneThatLosesForceIs() {
        var scn = knowledgeOnTable();
        darkControlPhase(scn);
        assertEquals(0, darkTakes(scn, "drazin", "delivery"));
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("bewil"), TAKE));
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("battleplan"), TAKE));
        scn.DrainDSForcePileTo(1);
        assertEquals(1, darkTakes(scn, "bewil", "gate"));
        assertEquals(0, scn.GetDSForcePileCount());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("battleplan"), TAKE));
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("support")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("bays")));
    }

    @Test
    public void KnowledgeAndDefenseVUploadThatLosesForceIsNotCharged() {
        var scn = knowledgeOnTable();
        darkControlPhase(scn);
        assertEquals(0, darkTakes(scn, "drazin", "delivery"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("trooper"));
        int force = scn.GetDSForcePileCount();
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("support"));
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose card");
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
    }

    @Test
    public void KnowledgeAndDefenseVOpponentHasOwnFirstTimeThenPays1Force() {
        var scn = knowledgeOnTable();
        darkControlPhase(scn);
        assertEquals(0, darkTakes(scn, "drazin", "delivery"));
        lightControlPhase(scn);
        assertEquals(0, lightTakes(scn, "farmer1", "vaporator1"));
        assertEquals(1, lightTakes(scn, "farmer2", "vaporator2"));
    }

    @Test
    public void KnowledgeAndDefenseVOpponentsUploadThatAlreadyCostsForceIsNotCharged() {
        var scn = knowledgeOnTable();
        lightControlPhase(scn);
        assertEquals(0, lightTakes(scn, "farmer1", "vaporator1"));
        assertEquals(1, lightTakes(scn, "wedge", "slip"));
    }
}
