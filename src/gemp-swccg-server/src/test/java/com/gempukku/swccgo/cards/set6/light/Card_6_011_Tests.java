package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("droopy", "6_11");
                    put("kitonak", "6_23");
                    put("max", "6_28");
                    put("figrin", "1_9");
                    put("rebel", "1_28");
                    put("trooper", "1_28");
                    put("chamber", "6_81");
                    put("desert", "6_85");
                    put("seadune", "1_130");
                }},
                new HashMap<>() {{
                    put("storm", "1_247");
                    put("whirl", "6_148");
                    put("tarkin", "1_179");
                    put("generic", "7_281");
                    put("kashyyyk", "2_146");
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
    public void DroopyMcCoolStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("droopy").getBlueprint();

        assertEquals("Droopy McCool", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.KITONAK, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
        }});
    }

    private float attritionImmunity(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("droopy"));
    }

    @Test
    public void DroopyMcCoolIsPowerPlusTwoAtAnyDesertOrTatooineSiteOnly() {
        var scn = GetScenario();
        var droopy = scn.GetLSCard("droopy");
        var system = scn.GetDSCard("kashyyyk");
        var genericDesert = scn.GetDSCard("generic");
        var tatooineDesert = scn.GetLSCard("desert");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveLocationToTable(tatooineDesert);

        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), droopy);
        assertEquals(1, scn.GetPower(droopy));
        //Tatooine site that is not a desert
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), droopy);
        assertEquals(3, scn.GetPower(droopy));
        //Both at once does not add twice
        scn.MoveCardsToLocation(tatooineDesert, droopy);
        assertEquals(3, scn.GetPower(droopy));

        scn.MoveCardsToDSHand(genericDesert);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(genericDesert);
        scn.DSChooseCard(system);
        scn.PassAllResponses();
        scn.MoveCardsToLocation(genericDesert, droopy);
        assertEquals(3, scn.GetPower(droopy));
    }

    @Test
    public void DroopyMcCoolMayNotBeTargetedByGravelStorm() {
        var scn = GetScenario();
        var droopy = scn.GetLSCard("droopy");
        var rebel = scn.GetLSCard("rebel");
        var storm = scn.GetDSCard("storm");
        var duneSea = scn.GetLSCard("seadune");
        scn.MoveCardsToDSHand(storm);
        scn.StartGame();
        scn.MoveLocationToTable(duneSea);
        scn.MoveCardsToLocation(duneSea, droopy);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(storm));

        scn.MoveCardsToLocation(duneSea, rebel);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(storm));
    }

    @Test
    public void DroopyMcCoolIsNotMissingAtSandwhirl() {
        var scn = GetScenario();
        var droopy = scn.GetLSCard("droopy");
        var rebel = scn.GetLSCard("rebel");
        var whirl = scn.GetDSCard("whirl");
        var desert = scn.GetLSCard("desert");
        scn.MoveCardsToDSHand(whirl);
        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, droopy, rebel);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(whirl);
        scn.DSChooseCard(desert);
        scn.PassAllResponses();
        scn.DSChooseAction("Choose starting direction");
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertTrue(rebel.isMissing());
        assertFalse(droopy.isMissing());
    }

    @Test
    public void DroopyMcCoolIgnoresDesertLandspeedRequirements() {
        var scn = GetScenario();
        var droopy = scn.GetLSCard("droopy");
        var rebel = scn.GetLSCard("rebel");
        var desert = scn.GetLSCard("desert");
        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, droopy, rebel);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(droopy));
        assertFalse(scn.LSMoveAvailable(rebel));
    }

    @Test
    public void DroopyMcCoolMakesYourOtherKitonaksForfeitPlusTwoOnlyWhileAtAudienceChamber() {
        var scn = GetScenario();
        var droopy = scn.GetLSCard("droopy");
        var kitonak = scn.GetLSCard("kitonak");
        var max = scn.GetLSCard("max");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), kitonak, max);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), droopy);
        assertEquals(2, scn.GetForfeit(kitonak));

        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), droopy);
        assertEquals(4, scn.GetForfeit(kitonak));
        assertEquals(2, scn.GetForfeit(max));
        assertEquals(3, scn.GetForfeit(droopy));
    }

    @Test
    public void DroopyMcCoolIsImmuneToAttritionLessThanNumberOfYourMusiciansAnywhereOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("droopy"), scn.GetLSCard("rebel"));
        assertEquals(1, attritionImmunity(scn), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("max"));
        assertEquals(2, attritionImmunity(scn), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("figrin"), scn.GetLSCard("kitonak"));
        assertEquals(4, attritionImmunity(scn), scn.epsilon);
    }

    /** Droopy alone defends against Grand Moff Tarkin and a trooper and must answer 1 attrition. */
    private boolean droopyMustAnswerOneAttrition(boolean withAnotherMusicianElsewhere) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("droopy"), scn.GetDSCard("tarkin"), scn.GetDSFiller(1));
        if (withAnotherMusicianElsewhere) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("max"));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(1);
        scn.SkipBattleDestinyDraws(true);
        assertEquals(1, scn.GetDSTotalDestiny());
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        assertEquals(3, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.LSExpectDecision("Choose a card from battle to forfeit");
        return !scn.LSDecisionAvailable("if desired");
    }

    @Test
    public void DroopyMcCoolNeedsMoreMusiciansThanTheAttritionToIgnoreIt() {
        assertTrue(droopyMustAnswerOneAttrition(false));
        assertFalse(droopyMustAnswerOneAttrition(true));
    }
}
