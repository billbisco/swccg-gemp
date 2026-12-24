package com.gempukku.swccgo.cards.set1115.light;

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
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_001_Tests {
    private static final StartingSetup OutsideDeck = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("shield1", "13_1");
                put("shield2", "13_3");
                put("shield3", "13_4");
                put("shield4", "13_6");
                put("shield5", "13_8");
                put("shield6", "13_15");
                put("shield7", "13_16");
                put("shield8", "13_22");
                put("shield9", "13_30");
                put("shield10", "13_35");
                put("shield11", "13_37");
                put("professor", "1109_22");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) { }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1115_1");
                }},
                new HashMap<>() {{
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                OutsideDeck,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AngerFearAggressionVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("card").getBlueprint();
        assertEquals("Anger, Fear, Aggression", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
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

    private static final String PLAY = "Play a Defensive Shield or The Professor";

    /** Deploys the Starting Effect from hand and stacks its 12 cards. */
    private VirtualTableScenario withTwelveCardsUnderIt() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        for (int i = 1; i <= 11; i++) {
            scn.StackCardsFaceDownOn(card, scn.GetLSCard("shield" + i));
        }
        scn.StackCardsFaceDownOn(card, scn.GetLSCard("professor"));
        return scn;
    }

    private void play(VirtualTableScenario scn, String name) {
        scn.LSUseCardAction(scn.GetLSCard("card"), PLAY);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard(name)));
        scn.LSChooseCard(scn.GetLSCard(name));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard(name));
        scn.DSPass();
    }

    @Test
    public void AngerFearAggressionVPlaysThreeCardsFromUnderItPerGameIncludingTheProfessorOutsideDeployPhase() {
        var scn = withTwelveCardsUnderIt();
        scn.SkipToLSTurn(Phase.CONTROL);
        play(scn, "shield1");
        play(scn, "professor");
        play(scn, "shield2");
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), PLAY));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), PLAY));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("shield3")));
    }

    private VirtualTableScenario GetSearchScenario(String darkStartingEffect) {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1115_1");
                    put("farmer1", "7_33");
                    put("farmer2", "7_33");
                    put("farmer3", "7_33");
                    put("vaporator1", "1_41");
                    put("vaporator2", "1_41");
                    put("vaporator3", "1_41");
                    put("wedge", "2_23");
                    put("slip", "2_47");
                    put("yotts", "11_15");
                    put("failure", "7_70");
                    put("ride", "8_52");
                    put("looking", "8_64");
                    put("threepio", "1_5");
                    put("seezee", "1_6");
                }},
                new HashMap<>() {{
                    put("extra", darkStartingEffect);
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
                scn.GetLSCard("farmer3"), scn.GetLSCard("wedge"), scn.GetLSCard("yotts"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("drazin"), scn.GetDSCard("bewil"));
        scn.MoveCardsToDSHand(scn.GetDSCard("battleplan"), scn.GetDSCard("support"), scn.GetDSCard("delivery"), scn.GetDSCard("gate"),
                scn.GetDSCard("officer"), scn.GetDSCard("trooper"), scn.GetDSCard("bay"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bays"));
        scn.MoveCardsToLSHand(scn.GetLSCard("vaporator1"), scn.GetLSCard("vaporator2"), scn.GetLSCard("vaporator3"),
                scn.GetLSCard("slip"), scn.GetLSCard("looking"));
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

    private VirtualTableScenario withoutKnowledgeAndDefense() {
        var scn = GetSearchScenario("1_178");
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void AngerFearAggressionVFirstFreeUploadPerGameIsFreeAndEachLaterOneCosts1Force() {
        var scn = withoutKnowledgeAndDefense();
        lightControlPhase(scn);
        assertEquals(0, lightTakes(scn, "farmer1", "vaporator1"));
        assertEquals(1, lightTakes(scn, "farmer2", "vaporator2"));
        assertEquals(1, lightTakes(scn, "farmer3", "vaporator3"));
    }

    @Test
    public void AngerFearAggressionVFirstTimeIsPerGameNotPerTurn() {
        var scn = withoutKnowledgeAndDefense();
        lightControlPhase(scn);
        assertEquals(0, lightTakes(scn, "farmer1", "vaporator1"));
        scn.SkipToDSTurn();
        lightControlPhase(scn);
        assertEquals(1, lightTakes(scn, "farmer1", "vaporator2"));
    }

    @Test
    public void AngerFearAggressionVWithoutForceOnlyTheFirstFreeUploadIsAllowed() {
        var scn = withoutKnowledgeAndDefense();
        lightControlPhase(scn);
        scn.DrainLSForcePileTo(0);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(1);
        assertEquals(0, lightTakes(scn, "farmer1", "vaporator1"));
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("farmer2"), TAKE));
        assertEquals(1, lightTakes(scn, "farmer2", "vaporator2"));
        assertEquals(0, scn.GetLSForcePileCount());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("farmer3"), TAKE));
    }

    @Test
    public void AngerFearAggressionVUploadThatAlreadyCostsForceIsNotCharged() {
        var scn = withoutKnowledgeAndDefense();
        lightControlPhase(scn);
        assertEquals(0, lightTakes(scn, "farmer1", "vaporator1"));
        assertEquals(1, lightTakes(scn, "wedge", "slip"));
    }

    @Test
    public void AngerFearAggressionVUploadThatCostsForceDoesNotUseUpTheFirstFreeOne() {
        var scn = withoutKnowledgeAndDefense();
        lightControlPhase(scn);
        assertEquals(1, lightTakes(scn, "wedge", "slip"));
        assertEquals(0, lightTakes(scn, "farmer1", "vaporator1"));
        assertEquals(1, lightTakes(scn, "farmer2", "vaporator2"));
    }

    @Test
    public void AngerFearAggressionVOpponentHasOwnFirstTimeThenPays1Force() {
        var scn = withoutKnowledgeAndDefense();
        lightControlPhase(scn);
        assertEquals(0, lightTakes(scn, "farmer1", "vaporator1"));
        darkControlPhase(scn);
        assertEquals(0, darkTakes(scn, "drazin", "delivery"));
        assertEquals(1, darkTakes(scn, "bewil", "gate"));
    }

    @Test
    public void AngerFearAggressionVTogetherWithTheSet15KnowledgeAndDefenseCosts1ForceOnly() {
        var scn = GetSearchScenario("1115_52");
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"), scn.GetDSCard("extra"));
        lightControlPhase(scn);
        assertEquals(0, lightTakes(scn, "farmer1", "vaporator1"));
        assertEquals(1, lightTakes(scn, "farmer2", "vaporator2"));
    }

    @Test
    public void AngerFearAggressionVClauseIsOffWhileTheSet15KnowledgeAndDefenseIsOnTable() {
        var scn = GetSearchScenario("1115_52");
        var knowledge = scn.GetDSCard("extra");
        scn.ApplyAdHocModifier(new CancelsGameTextModifier(scn.GetLSCard("card"), knowledge));
        lightControlPhase(scn);
        assertEquals(0, lightTakes(scn, "farmer1", "vaporator1"));
        //test: only its own text could charge here, and that is off while the other card is on table
        assertEquals(0, lightTakes(scn, "farmer2", "vaporator2"));
        scn.MoveCardsToTopOfOwnUsedPile(knowledge);
        assertEquals(1, lightTakes(scn, "farmer3", "vaporator3"));
    }

    @Test
    public void AngerFearAggressionVOtherKnowledgeAndDefenseDoesNotTurnTheClauseOff() {
        var scn = GetSearchScenario("200_110");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("extra"));
        lightControlPhase(scn);
        assertEquals(0, lightTakes(scn, "farmer1", "vaporator1"));
        assertEquals(1, lightTakes(scn, "farmer2", "vaporator2"));
    }

    @Test
    public void AngerFearAggressionVUploadOfSeveralCardsAtOnceCosts1ForceOnly() {
        var scn = withoutKnowledgeAndDefense();
        lightControlPhase(scn);
        assertEquals(0, lightTakes(scn, "farmer1", "vaporator1"));
        var threepio = scn.GetLSCard("threepio");
        var seezee = scn.GetLSCard("seezee");
        scn.MoveCardsToBottomOfLSReserveDeck(threepio, seezee);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("looking"), "Take cards into hand from Reserve Deck");
        scn.PassAllResponsesUntil("Choose card");
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.LSChooseCard(threepio);
        scn.PassAllResponsesUntil("Choose card");
        scn.LSChooseCard(seezee);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, threepio, seezee);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void AngerFearAggressionVUploadOfACombinationOfCardsCosts1ForceOnly() {
        var scn = withoutKnowledgeAndDefense();
        lightControlPhase(scn);
        assertEquals(0, lightTakes(scn, "farmer1", "vaporator1"));
        var failure = scn.GetLSCard("failure");
        var ride = scn.GetLSCard("ride");
        scn.MoveCardsToBottomOfLSReserveDeck(failure, ride);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("yotts"), "Take cards into hand from Reserve Deck");
        scn.PassAllResponsesUntil("Choose Mechanical Failure");
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.LSChooseCard(failure);
        scn.LSChooseCards(failure, ride);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, failure, ride);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }
}
