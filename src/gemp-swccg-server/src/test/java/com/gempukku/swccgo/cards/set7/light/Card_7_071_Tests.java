package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

/** Meditation */
public class Card_7_071_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_71"); // Meditation
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("blaster", "1_152"); // Blaster
                    put("blaster2", "1_152"); // Blaster
                    put("red3", "1_145"); // Red 3
                    put("yavin", "1_135"); // Yavin 4
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MeditationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Meditation", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    /** Your deploy phase: Luke, Leia and Motti are at Chasm Walkway, and Meditation deploys on Luke. */
    private VirtualTableScenario GetMeditationJustDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetDSCard("motti"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("blaster2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("leia"), scn.GetDSCard("motti")));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("card")));
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    /** The opponent's next turn, in the weapons segment of the battle that the opponent initiates at the site. */
    private VirtualTableScenario GetBattleOnSubsequentTurn() {
        var scn = GetMeditationJustDeployed();
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        return scn;
    }

    private boolean IsMottiHit(String shooter, String blaster, int destiny) {
        var scn = GetBattleOnSubsequentTurn();
        assertEquals(3, scn.GetDefense(scn.GetDSCard("motti")));
        scn.DSPass();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard(blaster), "Fire");
        scn.LSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        return scn.GetDSCard("motti").isHit();
    }

    @Test
    public void MeditationLostWhenCharacterBattlesOnTheTurnItDeploys() {
        var scn = GetMeditationJustDeployed();
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void MeditationAddsThreeToTotalWeaponDestinyOfItsCharacterOnly() {
        assertTrue(IsMottiHit("luke", "blaster", 1));
        assertFalse(IsMottiHit("luke", "blaster", 0));
        assertFalse(IsMottiHit("leia", "blaster2", 1));
    }

    @Test
    public void MeditationAddsOneBattleDestinyOnSubsequentTurn() {
        var scn = GetBattleOnSubsequentTurn();
        assertEquals(2, scn.GetLSBattleDestinyCount());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("card")));
    }

    @Test
    public void MeditationLostAtEndOfBattleOnSubsequentTurn() {
        var scn = GetBattleOnSubsequentTurn();
        scn.SkipToDamageSegment(false);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void MeditationIgnoresBattleThatItsCharacterIsNotIn() {
        var scn = GetMeditationJustDeployed();
        var otherSite = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(otherSite, scn.GetLSCard("leia"), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(otherSite);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSBattleDestinyCount());
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("card")));
    }

    @Test
    public void MeditationDoesNothingInBattleAtSystem() {
        var scn = GetMeditationJustDeployed();
        var system = scn.GetLSCard("yavin");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetLSCard("red3"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("red3"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSInitiateBattle(system);
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.SkipToDamageSegment(false);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("card")));
    }
}
