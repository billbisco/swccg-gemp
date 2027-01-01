package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "9_90");
                    put("obiwan", "1_21");
                    put("obisaber", "1_157");
                    put("leia", "1_17");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("aurra", "11_51");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("vsaber", "1_314");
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
    public void AurraSingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("aurra").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
            add(Keyword.FEMALE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.AURRA);
        }});
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** Dark Side wins a battle with Aurra and Light Side forfeits the card. */
    private void DSBattlesAndLSForfeits(VirtualTableScenario scn, PhysicalCardImpl first) {
        var aurra = scn.GetDSCard("aurra");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, aurra, vader, tarkin, scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(first);
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("Choose card to put on Lost Pile"));
        scn.LSChooseCard(first);
    }

    @Test
    public void AurraSingStealsLightsaberFromOpponentsCharacterJustLostWherePresent() {
        var scn = GetScenario();
        //test1: Luke's Lightsaber is now carried by Aurra
        //test2: only once per turn: Obi-Wan's Lightsaber stays in Light Side's Lost Pile
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var obiwan = scn.GetLSCard("obiwan");
        var obisaber = scn.GetLSCard("obisaber");
        var aurra = scn.GetDSCard("aurra");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, obiwan);
        scn.AttachCardsTo(luke, saber);
        scn.AttachCardsTo(obiwan, obisaber);
        DSBattlesAndLSForfeits(scn, luke);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(aurra));
        scn.DSUseCardAction(aurra, "Steal");
        scn.DSChooseCard(saber);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(aurra, saber)); //test1
        scn.LSChooseCard(obiwan);
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("Choose card to put on Lost Pile"));
        scn.LSChooseCard(obiwan);
        PassResponsesUntil(scn, () -> obiwan.getZone() == Zone.LOST_PILE && scn.DSAnyDecisionsAvailable());
        assertFalse(scn.DSCardActionAvailable(aurra));
        assertInZone(Zone.LOST_PILE, obiwan, obisaber); //test2
    }

    @Test
    public void AurraSingMayDeclineToStealLightsaber() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var aurra = scn.GetDSCard("aurra");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.AttachCardsTo(luke, saber);
        DSBattlesAndLSForfeits(scn, luke);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(aurra, "Steal"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, luke, saber);
    }

    @Test
    public void AurraSingDoesNotStealOtherWeapons() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var aurra = scn.GetDSCard("aurra");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.AttachCardsTo(luke, blaster);
        DSBattlesAndLSForfeits(scn, luke);
        PassResponsesUntil(scn, () -> luke.getZone() == Zone.LOST_PILE && scn.DSAnyDecisionsAvailable());
        assertFalse(scn.DSCardActionAvailable(aurra));
    }

    @Test
    public void AurraSingUsesAnyStolenLightsaberAndGainsImmunityFromIt() {
        var scn = GetScenario();
        //test1: immune to attrition < 3 without a lightsaber
        //test2: immune to attrition < 5 with the stolen lightsaber
        //test3: she fires Luke's Lightsaber, which otherwise only Luke may use
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var leia = scn.GetLSCard("leia");
        var aurra = scn.GetDSCard("aurra");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var query = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, luke);
        scn.AttachCardsTo(luke, saber);
        DSBattlesAndLSForfeits(scn, luke);
        assertEquals(3, query.getImmunityToAttritionLessThan(scn.gameState(), aurra), scn.epsilon); //test1
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(aurra));
        scn.DSUseCardAction(aurra, "Steal");
        scn.DSChooseCard(saber);
        scn.PassAllResponses();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(5, query.getImmunityToAttritionLessThan(scn.gameState(), aurra), scn.epsilon); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(site, leia);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
        assertTrue(leia.isHit()); //test3
    }

    @Test
    public void AurraSingGainsHigherImmunityFromHerOwnLightsaberToo() {
        var scn = GetScenario();
        var aurra = scn.GetDSCard("aurra");
        var vsaber = scn.GetDSCard("vsaber");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aurra);
        scn.AttachCardsTo(aurra, vsaber);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), aurra), scn.epsilon);
    }
}
