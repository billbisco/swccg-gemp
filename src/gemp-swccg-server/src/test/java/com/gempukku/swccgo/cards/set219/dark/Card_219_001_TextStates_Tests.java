package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.onTable;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** A Great Tactician Creates Plans / The Result Is Often Resentment: the August and December 2022 texts. */
public class Card_219_001_TextStates_Tests {
    @Test
    public void AGreatTacticianCreatesPlansOlderTexts() {
        info("219_1o", "Printed", LocalDate.of(2022, 8, 10),
                "Deploy Lothal system, Advanced Projects Laboratory, Imperial Complex, and Thrawn's Art Collection. For remainder of game, you may not deploy [Episode I] (or [Episode VII]) cards with ability or [Presence], or any admiral (except Thrawn). While this side up, Imperial Star Destroyers deploy -1 (-3 if Chimaera). Once per turn, may [download] a battleground system (or a site to Lothal). Flip this card during any deploy phase if Thrawn at a battleground and two or more artwork cards on table.");
        info("219_1o1", "PC-E1", LocalDate.of(2022, 12, 12),
                "Deploy Lothal system, Advanced Projects Laboratory, Imperial Complex, and Thrawn's Art Collection. For remainder of game, you may not deploy Chiraneau or [Episode I] (or [Episode VII]) cards with ability or [Presence]. Once per turn, may [download] a battleground system (or a site to Lothal). While this side up, Imperial Star Destroyers deploy -1 (-3 if Chimaera). Flip this card during any deploy phase if Thrawn at a battleground and two artwork cards on table.");
        for (String id : new String[]{"219_1o", "219_1o1"}) {
            var scn = scenario("L:x=1_28");
            scn.StartGame();
            var objective = onTable(scn, scn.DS, id);
            scn.gameState().flipCard(scn.game(), objective, true);
            var back = objective.getBlueprint();
            assertEquals(Title.The_Result_Is_Often_Resentment, back.getTitle());
            assertTrue(back.getGameText(), back.getGameText().contains("If it is a weapon, cancel the battle. Otherwise, if possible,"));
            assertTrue(back.getGameText(), back.getGameText().contains("(3-4) opponent excludes their character from battle;"));
            assertEquals("219_1_BACK", back.getTextState().currentId());
        }
    }

    @Test
    public void AGreatTacticianCreatesPlansStopsAdmiralsOrChiraneauByText() {
        for (String id : new String[]{"219_1o", "219_1o1", "219_1"}) {
            var scn = scenario("D:chiraneau=9_97", "D:admiral=3_82", "D:thrawn=207_21", "D:rey=204_39", "L:x=1_28");
            scn.StartGame();
            onTable(scn, scn.DS, id);
            scn.MoveCardsToDSHand(scn.GetDSCard("chiraneau"), scn.GetDSCard("admiral"), scn.GetDSCard("thrawn"), scn.GetDSCard("rey"));
            toPhase(scn, scn.DS, Phase.DEPLOY, 12);
            assertFalse(id, scn.DSCardPlayAvailable(scn.GetDSCard("chiraneau"))); // an admiral, and named in the later texts
            assertEquals(id, !id.equals("219_1o"), scn.DSCardPlayAvailable(scn.GetDSCard("admiral")));
            assertTrue(id, scn.DSCardPlayAvailable(scn.GetDSCard("thrawn")));
            assertFalse(id, scn.DSCardPlayAvailable(scn.GetDSCard("rey"))); // [Episode VII]
        }
    }

    @Test
    public void AGreatTacticianCreatesPlansChimaeraDeploysForThreeLessAnywhere() {
        for (String id : new String[]{"219_1o", "219_1o1", "219_1"}) {
            var scn = scenario("D:chimaera=9_154", "D:destroyer=1_302", "D:system=1_282", "L:x=1_28");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("system"));
            onTable(scn, scn.DS, id);
            scn.MoveCardsToDSHand(scn.GetDSCard("chimaera"), scn.GetDSCard("destroyer"));
            toPhase(scn, scn.DS, Phase.DEPLOY, 12);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCard(scn.GetDSCard("chimaera"));
            if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("system")))
                scn.DSChooseCard(scn.GetDSCard("system"));
            settle(scn);
            assertEquals(id, force - (id.equals("219_1") ? 8 : 6), scn.GetDSForcePileCount());
        }
    }

    /** Dark Side studies the artwork card at the start of a battle. */
    private static VirtualTableScenario study(String id, String artwork) {
        var scn = scenario("D:collection=219_20", "D:thrawn=207_21", "D:tarkin=1_171", "L:luke=1_19", "L:han=1_11", "L:artwork=" + artwork);
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var objective = onTable(scn, scn.DS, id);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("collection"));
        scn.StackCardsOn(scn.GetDSCard("collection"), scn.GetLSCard("artwork"));
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.MoveCardsToLocation(site, scn.GetDSCard("thrawn"), scn.GetDSCard("tarkin"), scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        stepUntil(scn, () -> offered(scn, scn.DS, objective, "Study artwork"));
        scn.DSUseCardAction(objective, "Study artwork");
        scn.PassAllResponses();
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("artwork")))
            scn.DSChooseCard(scn.GetLSCard("artwork"));
        return scn;
    }

    @Test
    public void TheResultIsOftenResentmentWeaponArtworkCancelsTheBattle() {
        for (String id : new String[]{"219_1o", "219_1o1", "219_1"}) {
            var scn = study(id, "1_155"); // Jedi Lightsaber
            stepUntil(scn, () -> !scn.IsActiveBattle() || scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions());
            assertEquals(id, !id.equals("219_1"), !scn.IsActiveBattle());
            assertEquals(id, Zone.LOST_PILE, zone(scn.GetLSCard("artwork")));
        }
    }

    @Test
    public void TheResultIsOftenResentmentDestinyThreeMakesOpponentExcludeTheirCharacter() {
        for (String id : new String[]{"219_1o", "219_1o1"}) {
            var scn = study(id, "5_69"); // Smoke Screen, destiny 3
            stepUntil(scn, () -> scn.LSDecisionAvailable("exclude"));
            assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("tarkin")));
            scn.LSChooseCard(scn.GetLSCard("han"));
            stepUntil(scn, () -> scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions());
            assertFalse(id, scn.IsParticipatingInBattle(scn.GetLSCard("han")));
            assertTrue(id, scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
            assertEquals(id, Zone.LOST_PILE, zone(scn.GetLSCard("artwork")));
        }
    }
}
