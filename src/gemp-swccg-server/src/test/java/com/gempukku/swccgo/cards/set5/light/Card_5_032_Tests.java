package com.gempukku.swccgo.cards.set5.light;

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
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Armed And Dangerous */
public class Card_5_032_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_32"); // Armed And Dangerous
                    put("han", "1_11"); // Han Solo
                    put("luke", "1_19"); // Luke Skywalker
                    put("pistol", "1_154"); // Han's Heavy Blaster Pistol
                    put("saber", "9_90"); // Luke's Lightsaber
                    put("blaster", "1_152"); // Blaster
                    put("xwing", "1_146"); // X-wing
                    put("doallyn", "1116_36"); // Sergeant Doallyn
                    put("axe", "6_90"); // Vibro-Ax
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("epic", "5_129"); // Epic Duel
                    put("obsession", "101_6"); // Vader's Obsession
                    put("tatooine", "1_289"); // Tatooine
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ArmedAndDangerousStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Armed And Dangerous", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** Dark Side initiates a battle at a site against Han; the given cards are in Light Side's hand. */
    private VirtualTableScenario GetBattle(String... hand) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        for (String name : hand) scn.MoveCardsToLSHand(scn.GetLSCard(name));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainLSForcePileTo(0);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("Battle just initiated"));
        return scn;
    }
    @Test
    public void ArmedAndDangerousDeploysMatchingWeaponFromHandForFreeWhenBattleJustInitiated() {
        var scn = GetBattle("pistol", "saber", "blaster");
        scn.LSPlayCard(scn.GetLSCard("card"), "from hand");
        PassResponsesUntil(scn, () -> scn.IsAttachedTo(scn.GetLSCard("han"), scn.GetLSCard("pistol")));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("han"), scn.GetLSCard("pistol")));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }
    @Test
    public void ArmedAndDangerousDeploysMatchingWeaponFromReserveDeck() {
        var scn = GetBattle();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "from hand"));
        scn.LSPlayCard(scn.GetLSCard("card"), "from Reserve Deck");
        scn.PassAllResponsesUntil("Choose");
        scn.LSChooseCard(scn.GetLSCard("pistol"));
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("han"))) scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("han"), scn.GetLSCard("pistol")));
    }
    @Test
    public void ArmedAndDangerousMayNotDeployWeaponThatMatchesNoParticipatingCharacter() {
        var scn = GetBattle("saber", "blaster");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "from hand"));
    }
    @Test
    public void ArmedAndDangerousDoesNotDeployNonUniqueMatchingWeapon() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("doallyn"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("axe"));
        assertTrue(scn.game().getModifiersQuerying().isMatchingPair(scn.gameState(), scn.GetLSCard("doallyn"), scn.GetLSCard("axe")));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("Battle just initiated"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "from hand"));
    }
    @Test
    public void ArmedAndDangerousDeploysMatchingWeaponWhenDuelJustInitiated() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("epic"));
        scn.MoveCardsToDSHand(scn.GetDSCard("obsession"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("saber"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(scn.GetDSCard("obsession"), "Initiate epic duel");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.LSPlayCard(scn.GetLSCard("card"), "from hand");
        PassResponsesUntil(scn, () -> scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("saber")));
        assertTrue(scn.gameState().isDuringDuel());
    }
    @Test
    public void ArmedAndDangerousMayNotBePlayedForBattleAtSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("pistol"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSCard("tatooine"), "Initiate battle");
        scn.PassForceUseResponses();
        PassResponsesUntil(scn, () -> scn.AwaitingDSWeaponsSegmentActions() || scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    /** Han and Luke are both in the battle, and both could carry Han's Heavy Blaster Pistol. */
    private void DeployPistolWithHanAndLukeInBattle(String from) {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var pistol = scn.GetLSCard("pistol");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han, luke, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        if (from.equals("from hand"))
            scn.MoveCardsToLSHand(pistol);
        else
            scn.MoveCardsToTopOfLSReserveDeck(pistol);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("Battle just initiated"));
        scn.LSPlayCard(scn.GetLSCard("card"), from);
        if (from.equals("from Reserve Deck")) {
            scn.PassAllResponsesUntil("Choose");
            scn.LSChooseCard(pistol);
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(han, pistol));
    }

    @Test
    public void ArmedAndDangerousDeploysMatchingWeaponOnlyOnTheCharacterItMatches() {
        DeployPistolWithHanAndLukeInBattle("from hand");
        DeployPistolWithHanAndLukeInBattle("from Reserve Deck");
    }
}
