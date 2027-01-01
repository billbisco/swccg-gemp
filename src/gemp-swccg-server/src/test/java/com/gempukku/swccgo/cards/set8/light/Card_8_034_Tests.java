package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Aim High */
public class Card_8_034_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_34"); // Aim High
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                    put("blaster", "1_152"); // Blaster
                    put("rifle", "1_153"); // Blaster Rifle
                    put("saber", "1_155"); // Jedi Lightsaber
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("carida", "8_156"); // Carida
                    put("tie", "1_304"); // TIE Fighter
                    put("snowtrooper", "3_91"); // Snowtrooper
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
    public void AimHighStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Aim High", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void AimHighAddsFiveToTotalPowerAfterFiringTwoWeapons() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var blaster = scn.GetLSCard("blaster");
        var rifle = scn.GetLSCard("rifle");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        scn.MoveCardsToLocation(lsSite, luke, han, vader);
        scn.AttachCardsTo(luke, blaster);
        scn.AttachCardsTo(han, rifle);
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        int power = scn.GetLSTotalPower();
        FireAtVader(scn, blaster, 1);
        assertEquals(power, scn.GetLSTotalPower());
        FireAtVader(scn, rifle, 1);
        assertEquals(power + 5, scn.GetLSTotalPower());
    }

    @Test
    public void AimHighDoesNotCountLightsaber() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var rifle = scn.GetLSCard("rifle");
        var saber = scn.GetLSCard("saber");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        scn.MoveCardsToLocation(lsSite, luke, han, vader);
        scn.AttachCardsTo(luke, saber);
        scn.AttachCardsTo(han, rifle);
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        int power = scn.GetLSTotalPower();
        FireAtVader(scn, rifle, 1);
        FireAtVader(scn, saber, 2);
        assertEquals(power, scn.GetLSTotalPower());
    }

    @Test
    public void AimHighOpponentMayUseForceToRetrieve() {
        var scn = GetScenario();
        var snowtrooper = scn.GetDSCard("snowtrooper");

        Retrieve(scn, 3);
        int force = scn.GetDSForcePileCount();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertInHand(snowtrooper);
    }

    @Test
    public void AimHighCancelsRetrievalWhenOpponentDeclinesToUseForce() {
        var scn = GetScenario();
        var snowtrooper = scn.GetDSCard("snowtrooper");

        Retrieve(scn, 3);
        int force = scn.GetDSForcePileCount();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, snowtrooper);
    }

    @Test
    public void AimHighCancelsRetrievalWhenOpponentHasNoForceToUse() {
        var scn = GetScenario();
        var snowtrooper = scn.GetDSCard("snowtrooper");

        Retrieve(scn, 0);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertInZone(Zone.LOST_PILE, snowtrooper);
    }

    private void FireAtVader(VirtualTableScenario scn, PhysicalCardImpl weapon, int draws) {
        for (int i = 0; i < draws; ++i)
            scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(weapon, "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        scn.DSPass();
    }

    private void Retrieve(VirtualTableScenario scn, int force) {
        var card = scn.GetLSCard("card");
        var carida = scn.GetDSCard("carida");
        var tie = scn.GetDSCard("tie");
        var snowtrooper = scn.GetDSCard("snowtrooper");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        scn.MoveLocationToTable(carida);
        scn.MoveCardsToLocation(carida, tie);
        scn.MoveCardsToTopOfDSLostPile(snowtrooper);
        scn.EnsureDSForcePile(force);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(force);
        scn.DSUseCardAction(carida, "Retrieve");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSChooseCard(snowtrooper);
        scn.PassAllResponses();
    }
}
