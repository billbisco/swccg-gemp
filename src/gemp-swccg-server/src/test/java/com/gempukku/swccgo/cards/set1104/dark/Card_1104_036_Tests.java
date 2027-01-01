package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1104_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("torpedoes", "1_158");
                    put("pivot", "7_98");
                }},
                new HashMap<>() {{
                    put("dsg", "1104_36");
                    put("devastator", "1_301");
                    put("tatooine", "1_289");
                    put("destroyer", "1_302");
                    put("tie", "1_304");
                    put("deckTie", "1_304");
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
    public void DeflectorShieldGeneratorsStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dsg").getBlueprint();

        assertEquals("Deflector Shield Generators", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.DEVICE);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DeflectorShieldGeneratorsStarDestroyerIsPowerPlusTwo() {
        var scn = GetScenario();
        var dsg = scn.GetDSCard("dsg");
        var devastator = scn.GetDSCard("devastator");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator);
        int printed = scn.GetPower(devastator);
        scn.AttachCardsTo(devastator, dsg);
        assertEquals(printed + 2, scn.GetPower(devastator), scn.epsilon);
    }

    @Test
    public void DeflectorShieldGeneratorsDeployOnYourStarDestroyerOnly() {
        var scn = GetScenario();
        var system = scn.GetDSCard("tatooine");
        var dsg = scn.GetDSCard("dsg");
        var destroyer = scn.GetDSCard("destroyer");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, destroyer, tie, scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(dsg);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(dsg);
        assertTrue(scn.DSHasCardChoiceAvailable(destroyer));
        assertFalse(scn.DSHasCardChoiceAvailable(tie));
        scn.DSChooseCard(destroyer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(destroyer, dsg));
    }

    private void destroyerWithGeneratorsAtTatooine(VirtualTableScenario scn, PhysicalCardImpl... others) {
        var system = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard("destroyer"));
        scn.MoveCardsToLocation(system, others);
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("dsg"));
    }

    @Test
    public void DeflectorShieldGeneratorsGiveImmunityToAttritionLessThanThree() {
        var scn = GetScenario();
        var devastator = scn.GetDSCard("devastator");
        destroyerWithGeneratorsAtTatooine(scn, devastator);
        scn.SkipToDSTurn();
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("destroyer")), scn.epsilon);
        assertFalse(scn.IsImmuneToAttrition(devastator));
        assertEquals(10, scn.GetPower(scn.GetDSCard("destroyer")));
        assertEquals(9, scn.GetPower(devastator));
    }

    @Test
    public void DeflectorShieldGeneratorsStarshipMayNotBeTargetedByOpponentsStarshipWeapons() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        var xwing = scn.GetLSCard("xwing");
        var torpedoes = scn.GetLSCard("torpedoes");
        destroyerWithGeneratorsAtTatooine(scn, tie, xwing);
        scn.AttachCardsTo(xwing, torpedoes);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("tatooine"));
        scn.LSUseCardAction(torpedoes);
        assertTrue(scn.LSHasCardChoiceAvailable(tie));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("destroyer")));
    }

    @Test
    public void DeflectorShieldGeneratorsMakeStarDestroyersOfBothPlayersDestinyPlusOne() {
        var scn = GetScenario();
        destroyerWithGeneratorsAtTatooine(scn);
        scn.SkipToDSTurn();
        assertEquals(2, scn.GetDestiny(scn.GetDSCard("destroyer")));
        assertEquals(2, scn.GetDestiny(scn.GetDSCard("devastator")));
        assertEquals(1, scn.GetDestiny(scn.GetDSCard("tie")));
    }

    @Test
    public void DeflectorShieldGeneratorsAddOneToYourForceGenerationHereOnly() {
        var scn = GetScenario();
        var system = scn.GetDSCard("tatooine");
        var querying = scn.game().getModifiersQuerying();
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard("destroyer"));
        float yours = querying.getForceGenerationFromLocation(scn.gameState(), system, scn.DS);
        float opponents = querying.getForceGenerationFromLocation(scn.gameState(), system, scn.LS);
        float elsewhere = querying.getForceGenerationFromLocation(scn.gameState(), scn.GetDSStartingLocation(), scn.DS);
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("dsg"));
        scn.SkipToDSTurn();
        assertEquals(yours + 1, querying.getForceGenerationFromLocation(scn.gameState(), system, scn.DS), scn.epsilon);
        assertEquals(opponents, querying.getForceGenerationFromLocation(scn.gameState(), system, scn.LS), scn.epsilon);
        assertEquals(elsewhere, querying.getForceGenerationFromLocation(scn.gameState(), scn.GetDSStartingLocation(), scn.DS), scn.epsilon);
    }

    @Test
    public void DeflectorShieldGeneratorsDeployATieHereFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var dsg = scn.GetDSCard("dsg");
        var deckTie = scn.GetDSCard("deckTie");
        destroyerWithGeneratorsAtTatooine(scn);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(dsg, "TIE"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        scn.MoveCardsToTopOfDSReserveDeck(deckTie); // it may have been activated
        scn.DSUseCardAction(dsg, "TIE");
        scn.PassAllResponses();
        scn.DSChooseCard(deckTie);
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("tatooine"), deckTie);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(dsg, "TIE"));
    }

    @Test
    public void DeflectorShieldGeneratorsDoNotDeployATieDuringOpponentsDeployPhase() {
        var scn = GetScenario();
        destroyerWithGeneratorsAtTatooine(scn);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("dsg"), "TIE"));
    }

    @Test
    public void DeflectorShieldGeneratorsStarshipMayNotBeTargetedByOpponentsInterrupts() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        var xwing = scn.GetLSCard("xwing");
        var pivot = scn.GetLSCard("pivot");
        destroyerWithGeneratorsAtTatooine(scn, tie, xwing);
        scn.AttachCardsTo(xwing, scn.GetLSCard("torpedoes"));
        scn.MoveCardsToLSHand(pivot);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("tatooine"));
        scn.LSPlayCard(pivot);
        assertTrue(scn.LSHasCardChoiceAvailable(tie));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("destroyer")));
    }
}
