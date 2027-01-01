package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 215_17 against the current card. */
public class Card_215_017_TextStates_Tests {
    @Test
    public void RescueThePrincessPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "215_17o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "215_17", "Printed", LocalDate.of(2021, 6, 23),
                "Deploy Central Core, A Power Loss, Detention Block Corridor (with Prisoner 2187 imprisoned there), and Trash Compactor.\nFor remainder of game, Path Of Least Resistance is canceled. Your Death Star sites generate +1 Force for you and are immune to Set Your Course For Alderaan. Death Star sites may not be converted. You may not deploy Luke of ability > 4 or [Episode I] (or [Episode VII]) Jedi.\nFlip this card if Leia is present at a Death Star site and A Power Loss has been 'shut down' this game.");
        assertEquals(0, card.getDestiny(), 0.01);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintIconCheck(card, List.of(Icon.OBJECTIVE, Icon.SPECIAL_EDITION, Icon.VIRTUAL_SET_15));
        var back = scn.GetLSCard("card").getOtherSideBlueprint();
        assertEquals(Title.Sometimes_I_Amaze_Even_Myself, back.getTitle());
        assertEquals(7, back.getDestiny(), 0.01);
        assertEquals("215_17", back.getTextState().currentId());
        assertTrue(back.getGameText().startsWith("For remainder of game, I Can't Believe He's Gone may only add power in battles involving Leia or Luke."));
    }

    private static StartingSetup rescue(String id) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                HashMap<String, String> cards = StartingSetup.RescueThePrincessVObjective.Cards();
                cards.put("rescue", id);
                return cards;
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                StartingSetup.RescueThePrincessVObjective.Setup(scn);
            }
        };
    }

    private static VirtualTableScenario game(String id) {
        var scn = table(cards("least", "5_62", "obiwan", "1_21", "blaster", "1_152", "blaster2", "1_152", "rebel", "1_28", "gone", "11_19"),
                cards("vader", "1_168", "trooper", "1_194", "trooper2", "1_194"), rescue(id), StartingSetup.DefaultDSGroundLocation);
        scn.StartGame();
        return scn;
    }

    @Test
    public void RescueThePrincessPrintedStartsWithPrisoner2187ImprisonedAndDownloadsNoSites() {
        for (String id : new String[]{"215_17o", "215_17"}) {
            var scn = game(id);
            assertTrue(scn.GetLSCard("prisoner").isImprisoned());
            stepTo(scn, LS, Phase.DEPLOY);
            assertEquals(id.equals("215_17"), scn.LSCardActionAvailable(scn.GetLSCard("rescue"), "Deploy Death Star site"));
        }
    }

    @Test
    public void RescueThePrincessPrintedDoesNotImprisonLeiaAgainWhenSheIsForfeited() {
        var scn = game("215_17o");
        var prisoner = scn.GetLSCard("prisoner");
        scn.MoveCardsToLocation(scn.GetLSCard("core"), prisoner, scn.GetDSCard("vader"));
        battle(scn, DS, scn.GetLSCard("core"));
        for (int i = 0; i < 80 && scn.IsActiveBattle(); i++) {
            if (mayChoose(scn, LS, prisoner)) scn.LSChooseCard(prisoner);
            else step(scn);
        }
        settle(scn);
        assertInZone(Zone.LOST_PILE, prisoner);
    }

    @Test
    public void RescueThePrincessPrintedCancelsPathOfLeastResistance() {
        var scn = game("215_17o");
        scn.MoveOutOfPlay(scn.GetLSCard("power"));
        scn.MoveCardsToLocation(scn.GetLSCard("core"), scn.GetLSCard("rebel"));
        scn.MoveCardsToHand(scn.GetLSCard("least"));
        stepTo(scn, LS, Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("least"));
        choose(scn, LS, scn.GetLSCard("rebel"));
        if (mayChoose(scn, LS, scn.GetLSCard("corridor")))
            scn.LSChooseCard(scn.GetLSCard("corridor"));
        settle(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("least"));
        assertAtLocation(scn.GetLSCard("core"), scn.GetLSCard("rebel"));
    }

    @Test
    public void RescueThePrincessPrintedKeepsDeathStarSitesFromBeingConvertedAndAddsForceGeneration() {
        for (String id : new String[]{"215_17o", "215_17"}) {
            var scn = game(id);
            var core = scn.GetLSCard("core");
            var modifiers = scn.game().getModifiersQuerying();
            assertEquals(id.equals("215_17o"), modifiers.cannotBeConverted(scn.gameState(), core));
            assertEquals(core.getBlueprint().getIconCount(Icon.LIGHT_FORCE) + 1, modifiers.getForceGenerationFromLocation(scn.gameState(), core, LS), 0.01);
        }
    }

    private static VirtualTableScenario flipped(String id) {
        var scn = game(id);
        scn.MoveCardsToLocation(scn.GetLSCard("core"), scn.GetLSCard("prisoner"));
        scn.game().getModifiersQuerying().deathStarPowerIsShutDown();
        stepTo(scn, LS, Phase.CONTROL);
        assertEquals(Title.Sometimes_I_Amaze_Even_Myself, scn.GetLSCard("rescue").getBlueprint().getTitle());
        return scn;
    }

    @Test
    public void SometimesIAmazeEvenMyselfPrintedCostsOneForceForEveryBlasterHit() {
        for (String id : new String[]{"215_17o", "215_17"}) {
            var scn = flipped(id);
            var core = scn.GetLSCard("core");
            scn.MoveCardsToLocation(core, scn.GetLSCard("obiwan"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"));
            scn.AttachCardsTo(scn.GetLSCard("prisoner"), scn.GetLSCard("blaster"));
            scn.AttachCardsTo(scn.GetLSCard("rebel"), scn.GetLSCard("blaster2"));
            battle(scn, LS, core);
            int life = scn.GetDSLifeForceRemaining();
            for (String[] shot : new String[][]{{"blaster", "trooper"}, {"blaster2", "trooper2"}}) {
                passUntil(scn, LS, scn.GetLSCard(shot[0]), "Fire");
                scn.PrepareLSDestiny(7);
                scn.LSUseCardAction(scn.GetLSCard(shot[0]), "Fire");
                choose(scn, LS, scn.GetDSCard(shot[1]));
                for (int i = 0; i < 40 && !scn.AwaitingDSWeaponsSegmentActions(); i++)
                    step(scn);
                assertTrue(scn.GetDSCard(shot[1]).isHit());
            }
            assertEquals(id.equals("215_17o") ? 2 : 1, life - scn.GetDSLifeForceRemaining());
        }
    }

    @Test
    public void SometimesIAmazeEvenMyselfPrintedLimitsICantBelieveHesGoneInsteadOfCancelingIt() {
        for (String id : new String[]{"215_17o", "215_17"}) {
            var scn = flipped(id);
            scn.MoveCardsToSideOfTable(scn.GetLSCard("gone"));
            stepTo(scn, DS, Phase.CONTROL);
            if (id.equals("215_17")) {
                assertInZone(Zone.LOST_PILE, scn.GetLSCard("gone"));
                continue;
            }
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("gone"));
            assertFalse(addsPower(false));
            assertTrue(addsPower(true));
        }
    }

    private static boolean addsPower(boolean withLeia) {
        var scn = flipped("215_17o");
        scn.MoveCardsToSideOfTable(scn.GetLSCard("gone"));
        var site = withLeia ? scn.GetLSCard("core") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        battle(scn, LS, site);
        return offeredUntil(scn, LS, scn.GetLSCard("gone"), "Add 5", () -> scn.AwaitingLSWeaponsSegmentActions() || scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void SometimesIAmazeEvenMyselfPrintedFlipsWhenLeiaIsNotAtADeathStarSite() {
        var scn = flipped("215_17o");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("prisoner"));
        stepTo(scn, DS, Phase.CONTROL);
        assertEquals(Title.Rescue_The_Princess, scn.GetLSCard("rescue").getBlueprint().getTitle());
    }
}
