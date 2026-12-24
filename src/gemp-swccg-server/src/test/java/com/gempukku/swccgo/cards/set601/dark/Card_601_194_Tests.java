package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_194_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("levitation", "6_79");
                    put("luke", "1_19");
                    put("farm", "1_132");
                    put("trooper", "1_28");
                }},
                new HashMap<>()
                {{
                    put("effect", "601_194");
                    put("vader", "1_168");
                    put("dstrooper", "1_194");
                    put("dstrooper2", "1_194");
                    put("fett", "5_91");
                    put("blaster", "1_317");
                    put("blaster2", "1_317");
                    put("saber", "1_324");
                    put("artillery", "12_148");
                    put("farmds", "1_294");
                    put("inquisitor", "1_194");
                }},
                10,
                10,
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
    public void YoullBeDeadStatsAndKeywordsAreCorrect() {
        /**
         * Title: You'll Be Dead!
         * Side: Dark
         * Type: Effect
         * Uniqueness: Unique
         * Destiny: 3
         * Game Text: Deploy on table. Non-lightsaber weapons carried by your non-Dark Jedi characters may not be
         *              stolen. During your control phase, opponent loses 1 Force for each battleground site you
         *              control with a non-[Permanent Weapon] blaster present. Imperial Artillery is a Lost
         *              Interrupt. [Immune to Alter]
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("effect").getBlueprint();

        assertEquals("You'll Be Dead!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.EFFECT, card.getCardCategory());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void InitiateBattleAgainstLuke(VirtualTableScenario scn) {
    var marketplace = scn.GetDSCard("starting-location");
    scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
    scn.MoveCardsToLocation(marketplace, scn.GetLSCard("luke"), scn.GetDSCard("dstrooper"), scn.GetDSCard("vader"));
    scn.MoveCardsToLSHand(scn.GetLSCard("levitation"));
    scn.DSActivateForceCheat(4);
    scn.LSActivateForceCheat(4);
    scn.SkipToPhase(Phase.BATTLE);
    scn.DSInitiateBattle(marketplace);
    scn.PassForceUseResponses();
    }

    @Test
    public void YoullBeDeadStopsNonLightsaberWeaponOfNonDarkJediBeingStolen() {
        var scn = GetScenario();

        var levitation = scn.GetLSCard("levitation");
        var dstrooper = scn.GetDSCard("dstrooper");
        var blaster = scn.GetDSCard("blaster");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.AttachCardsTo(dstrooper, blaster);
        InitiateBattleAgainstLuke(scn);
        PassAllResponsesNeverOffering(scn, levitation);
    }

    @Test
    public void YoullBeDeadLetsWeaponOfDarkJediBeStolen() {
        var scn = GetScenario();

        var levitation = scn.GetLSCard("levitation");
        var vader = scn.GetDSCard("vader");
        var blaster = scn.GetDSCard("blaster");

        scn.StartGame();

        scn.AttachCardsTo(vader, blaster);
        InitiateBattleAgainstLuke(scn);
        assertTrue(scn.LSCardPlayAvailable(levitation));
    }

    @Test
    public void YoullBeDeadLetsLightsaberBeStolen() {
        var scn = GetScenario();

        var levitation = scn.GetLSCard("levitation");
        var dstrooper = scn.GetDSCard("dstrooper");
        var saber = scn.GetDSCard("saber");

        scn.StartGame();

        scn.AttachCardsTo(dstrooper, saber);
        InitiateBattleAgainstLuke(scn);
        assertTrue(scn.LSCardPlayAvailable(levitation));
    }

    @Test
    public void YoullBeDeadMakesOpponentLoseOneForceForEachBattlegroundSiteYouControlWithBlaster() {
        var scn = GetScenario();

        var farm = scn.GetLSCard("farm");
        var effect = scn.GetDSCard("effect");
        var dstrooper = scn.GetDSCard("dstrooper");
        var dstrooper2 = scn.GetDSCard("dstrooper2");
        var blaster = scn.GetDSCard("blaster");
        var blaster2 = scn.GetDSCard("blaster2");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(farm);
        scn.MoveCardsToDSSideOfTable(effect);
        scn.MoveCardsToLocation(marketplace, dstrooper);
        scn.MoveCardsToLocation(farm, dstrooper2);
        scn.MoveCardsToLocation(chasm, vader);
        scn.AttachCardsTo(dstrooper, blaster);
        scn.AttachCardsTo(dstrooper2, blaster2);
        scn.SkipToPhase(Phase.CONTROL);
        //not at the site where only Vader is
        scn.DSUseCardAction(effect, "Make opponent lose 2 Force");
        scn.PassAllResponses();
        int lost = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        //once each control phase
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(effect));
    }

    @Test
    public void YoullBeDeadDoesNothingWithoutBlasterAtControlledBattlegroundSite() {
        var scn = GetScenario();

        var trooper = scn.GetLSCard("trooper");
        var effect = scn.GetDSCard("effect");
        var dstrooper = scn.GetDSCard("dstrooper");
        var dstrooper2 = scn.GetDSCard("dstrooper2");
        var blaster = scn.GetDSCard("blaster");
        var marketplace = scn.GetDSCard("starting-location");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(effect);
        scn.MoveCardsToLocation(marketplace, dstrooper, trooper);
        scn.MoveCardsToLocation(chasm, dstrooper2);
        scn.AttachCardsTo(dstrooper, blaster);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(effect));
    }

    @Test
    public void YoullBeDeadMakesImperialArtilleryLostInterrupt() {
        var scn = GetScenario();

        var effect = scn.GetDSCard("effect");
        var artillery = scn.GetDSCard("artillery");
        var dstrooper = scn.GetDSCard("dstrooper");
        var blaster = scn.GetDSCard("blaster");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(effect);
        scn.MoveCardsToLocation(marketplace, dstrooper);
        scn.AttachCardsTo(dstrooper, blaster);
        scn.MoveCardsToDSHand(artillery);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(artillery);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertInZone(Zone.TOP_OF_LOST_PILE, artillery);
    }

    @Test
    public void YoullBeDeadLeavesImperialArtilleryUsedWhenNotOnTable() {
        var scn = GetScenario();

        var artillery = scn.GetDSCard("artillery");
        var dstrooper = scn.GetDSCard("dstrooper");
        var blaster = scn.GetDSCard("blaster");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, dstrooper);
        scn.AttachCardsTo(dstrooper, blaster);
        scn.MoveCardsToDSHand(artillery);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(artillery);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertInZone(Zone.TOP_OF_USED_PILE, artillery);
    }

    /** Passes every optional response and checks that none of them offered the given card. */
    private void PassAllResponsesNeverOffering(VirtualTableScenario scn, PhysicalCardImpl card) {
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")) {
            var offered = scn.GetADParamAsList(scn.GetDecidingPlayer(), "cardId");
            assertFalse(offered != null && offered.contains(String.valueOf(card.getCardId())));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
