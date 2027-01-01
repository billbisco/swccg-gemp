package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_066_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("artillery", "12_66");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("saber", "1_155");
                    put("permanent", "109_3");
                    put("temple", "1_138");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
                    put("sense", "1_267");
                    put("bantha", "1_307");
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
    public void RebelArtilleryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("artillery").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void LSControlPhase(VirtualTableScenario scn) {
        var artillery = scn.GetLSCard("artillery");
        scn.MoveCardsToLSHand(artillery);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSExpectDecision("Choose Control action");
    }

    @Test
    public void RebelArtilleryMakesOpponentLoseOneForceWithYourWeaponAtBattlegroundYouControl() {
        var scn = GetScenario();
        var artillery = scn.GetLSCard("artillery");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke);
        scn.AttachCardsTo(luke, blaster);
        LSControlPhase(scn);
        int lost = scn.GetDSLostPileCount();
        scn.LSPlayCard(artillery);
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertInZone(Zone.USED_PILE, artillery);
    }

    @Test
    public void RebelArtilleryCannotBePlayedWithOnlyALightsaberOrPermanentWeapon() {
        var scn = GetScenario();
        var artillery = scn.GetLSCard("artillery");
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var permanent = scn.GetLSCard("permanent");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, permanent);
        scn.AttachCardsTo(luke, saber);
        LSControlPhase(scn);
        assertFalse(scn.LSCardPlayAvailable(artillery));
    }

    @Test
    public void RebelArtilleryCannotBePlayedAtBattlegroundYouDoNotControl() {
        var scn = GetScenario();
        var artillery = scn.GetLSCard("artillery");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, vader);
        scn.AttachCardsTo(luke, blaster);
        LSControlPhase(scn);
        assertFalse(scn.LSCardPlayAvailable(artillery));
    }

    @Test
    public void RebelArtilleryCannotBePlayedAtSiteThatIsNoBattleground() {
        var scn = GetScenario();
        var artillery = scn.GetLSCard("artillery");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var temple = scn.GetLSCard("temple");

        scn.StartGame();
        scn.MoveLocationToTable(temple);
        scn.MoveCardsToLocation(temple, luke);
        scn.AttachCardsTo(luke, blaster);
        LSControlPhase(scn);
        assertFalse(scn.LSCardPlayAvailable(artillery));
    }

    @Test
    public void RebelArtilleryCannotBePlayedInOpponentsControlPhase() {
        var scn = GetScenario();
        var artillery = scn.GetLSCard("artillery");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke);
        scn.AttachCardsTo(luke, blaster);
        scn.MoveCardsToLSHand(artillery);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSExpectDecision("Choose Control action");
        assertFalse(scn.LSCardPlayAvailable(artillery));
    }

    /** Luke 'hits' the target with this weapon in battle while Light Side holds the card. */
    private void LukeFiresAt(VirtualTableScenario scn, PhysicalCardImpl weapon, PhysicalCardImpl target) {
        var artillery = scn.GetLSCard("artillery");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, target, stormtrooper);
        scn.AttachCardsTo(luke, weapon);
        scn.MoveCardsToLSHand(artillery);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(weapon);
        scn.LSChooseCard(target);
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().contains("ptional responses") && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(artillery)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(target.isHit());
    }

    @Test
    public void RebelArtilleryMakesOpponentLoseOneForceWhenYourWeaponHitsCharacter() {
        var scn = GetScenario();
        var artillery = scn.GetLSCard("artillery");
        var blaster = scn.GetLSCard("blaster");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        LukeFiresAt(scn, blaster, vader);
        int lost = scn.GetDSLostPileCount();
        scn.LSPlayCard(artillery);
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void RebelArtilleryCannotBePlayedWhenLightsaberHitsCharacter() {
        var scn = GetScenario();
        var artillery = scn.GetLSCard("artillery");
        var saber = scn.GetLSCard("saber");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        LukeFiresAt(scn, saber, vader);
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(artillery));
    }

    @Test
    public void RebelArtilleryCannotBePlayedWhenWeaponHitsVehicle() {
        var scn = GetScenario();
        var artillery = scn.GetLSCard("artillery");
        var blaster = scn.GetLSCard("blaster");
        var bantha = scn.GetDSCard("bantha");

        scn.StartGame();
        LukeFiresAt(scn, blaster, bantha);
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(artillery));
    }

    @Test
    public void RebelArtilleryIsImmuneToSense() {
        var scn = GetScenario();
        var artillery = scn.GetLSCard("artillery");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var vader = scn.GetDSCard("vader");
        var sense = scn.GetDSCard("sense");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToLocation(chasm, vader);
        scn.AttachCardsTo(luke, blaster);
        scn.MoveCardsToDSHand(sense);
        LSControlPhase(scn);
        scn.LSPlayCard(artillery);
        scn.DSExpectDecision("ptional responses");
        assertFalse(scn.DSCardPlayAvailable(sense));
    }
}
