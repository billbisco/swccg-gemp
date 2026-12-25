package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;
import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The Force Is Strong In My Family (217_50): older texts. 217_50o1 (PC-E1) does not protect your lightsabers; 217_50o reveals the characters. */
public class Card_217_050_TextStates_Tests extends ModernTextStateTestBase {
    private static final String MY_FATHER_HAS_IT = "My Father Has It";
    private static final String I_HAVE_IT = "I Have It";
    private static final String YOU_HAVE_THAT_POWER_TOO = "You Have That Power, Too";

    private static final StartingSetup RISE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>();
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("rise"));
        }
    };

    private VirtualTableScenario scenario(String familyId, String... more) {
        HashMap<String, String> light = cards("family", familyId, "rise", "217_51", "luke", "1_19", "yoda", "15_17",
                "kiAdi", "12_10", "han", "1_11", "dunes", "1_130", "saber", "1_155", "saddle", "210_1",
                "naboo", "12_78", "swamp", "12_80", "chambers", "14_49", "hutOnTable", "4_85", "hut", "4_89", "battleground", "1_132", "warRoom", "1_139", "yavin", "1_135");
        light.putAll(cards(more));
        return new VirtualTableScenario(light, cards("vader", "1_168", "levitation", "5_160"), 20, 20,
                StartingSetup.LSStartingLocation("217_34"), StartingSetup.DefaultDSGroundLocation, RISE, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    /** Plays through the start of the game, choosing this option (and revealing these characters). */
    private List<String> start(VirtualTableScenario scn, String choice, String... reveal) {
        List<String> options = new ArrayList<>();
        scn.StartGame();
        for (int i = 0; i < 20 && !scn.AwaitingDSActivatePhaseActions(); i++) {
            if (scn.LSDecisionAvailable("Choose an option")) {
                options.addAll(scn.LSGetMultipleChoices());
                scn.LSChoose(choice);
            } else if (scn.LSDecisionAvailable("Choose characters to reveal")) {
                assertTrue(scn.LSGetChoiceMin() >= 1);
                scn.LSChooseCards(Arrays.stream(reveal).map(scn::GetLSCard).toArray(PhysicalCardImpl[]::new));
            } else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("family"));
        return options;
    }

    @Test
    public void TheForceIsStrongInMyFamilyOlderTexts() {
        var printed = scenario("217_50o").GetLSCard("family");
        assertTextState(printed, "217_50", "Printed", LocalDate.of(2021, 12, 21));
        assertGameText("Deploy on table (only at start of game) and choose (reveal corresponding characters from Reserve Deck): My Father Has It: Anakin (and [Episode I] Obi-Wan) I Have It: [Reflections II] Luke (and [Set 1] Obi-Wan) You Have That Power, Too: Rey (and [Episode VII] Luke) Your total Force generation is +1. You may not deploy non-battleground locations (except Saddle and huts) or Jedi (except Yoda and the revealed cards). If you just initiated battle involving a Skywalker (or if opponent's Sidious just lost from table), may retrieve 1 Force.", printed);
        var errata = scenario("217_50o1").GetLSCard("family");
        assertTextState(errata, "217_50", "PC-E1", LocalDate.of(2022, 4, 21));
        assertGameText("Deploy on table (only at start of game) and choose: My Father Has It: Anakin (and [Episode I] Obi-Wan) I Have It: Luke (and [Set 1] Obi-Wan) You Have That Power, Too: Rey (and [Episode VII] Luke) [Set 16] Anakin is deploy -1. Your total Force generation is +1. You may not deploy Boss Nass' Chambers or Jedi (except Yoda and the chosen characters). If you just initiated battle involving a Skywalker (or if opponent's Sidious just lost from table), may retrieve 1 Force.", errata);
    }

    @Test
    public void TheForceIsStrongInMyFamilyPrintedOffersOnlyOptionsWithTheirCharacterInReserveDeck() {
        var scn = scenario("217_50o", "refLuke", "10_10", "jediLuke", "9_24");
        assertEquals(List.of(I_HAVE_IT), start(scn, I_HAVE_IT, "refLuke"));
        scn = scenario("217_50o", "refLuke", "10_10", "anakin", "216_21", "rey", "204_9");
        assertEquals(List.of(MY_FATHER_HAS_IT, I_HAVE_IT, YOU_HAVE_THAT_POWER_TOO), start(scn, I_HAVE_IT, "refLuke"));
        scn = scenario("217_50o", "jediLuke", "9_24");
        assertEquals(3, start(scn, I_HAVE_IT).size());
    }

    @Test
    public void TheForceIsStrongInMyFamilyPrintedAllowsOnlyTheRevealedJediAndYoda() {
        // Luke Skywalker, Rebel Scout ([Reflections II]) and Obi-Wan Kenobi ([Set 1]) are revealed; Luke Skywalker, Jedi Knight may not be
        var scn = scenario("217_50o", "refLuke", "10_10", "jediLuke", "9_24", "obiwan1", "201_4");
        start(scn, I_HAVE_IT, "refLuke", "obiwan1");
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLSHand(scn.GetLSCard("refLuke"), scn.GetLSCard("jediLuke"), scn.GetLSCard("obiwan1"), scn.GetLSCard("yoda"), scn.GetLSCard("kiAdi"), scn.GetLSCard("han"), scn.GetLSCard("luke"));
        scn.MoveLocationToTable(scn.GetLSCard("naboo"));
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveLocationToTable(scn.GetLSCard("hutOnTable"));
        ready(scn, LS, Phase.DEPLOY, 10);
        for (String may : List.of("refLuke", "obiwan1", "yoda", "han", "luke")) assertTrue(may, scn.LSDeployAvailable(scn.GetLSCard(may)));
        for (String mayNot : List.of("jediLuke", "kiAdi")) assertFalse(mayNot, scn.LSDeployAvailable(scn.GetLSCard(mayNot)));
    }

    @Test
    public void TheForceIsStrongInMyFamilyPrintedUnrevealedObiWanMayNotDeploy() {
        var scn = scenario("217_50o", "refLuke", "10_10", "obiwan1", "201_4");
        start(scn, I_HAVE_IT, "refLuke");
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLSHand(scn.GetLSCard("refLuke"), scn.GetLSCard("obiwan1"));
        ready(scn, LS, Phase.DEPLOY, 10);
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("refLuke")));
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("obiwan1")));
    }

    @Test
    public void TheForceIsStrongInMyFamilyPrintedForbidsNonBattlegroundLocationsExceptSaddleAndHuts() {
        for (boolean printed : new boolean[]{true, false}) {
            var scn = scenario(printed ? "217_50o" : "217_50o1", "refLuke", "10_10");
            start(scn, I_HAVE_IT, "refLuke");
            scn.MoveLocationToTable(scn.GetLSCard("naboo"));
            scn.MoveLocationToTable(scn.GetLSCard("hutOnTable"));
            scn.MoveCardsToLSHand(scn.GetLSCard("saddle"), scn.GetLSCard("hut"), scn.GetLSCard("dunes"), scn.GetLSCard("warRoom"), scn.GetLSCard("chambers"));
            ready(scn, LS, Phase.DEPLOY, 5);
            for (String may : List.of("saddle", "hut", "dunes")) assertTrue(may, scn.LSCardPlayAvailable(scn.GetLSCard(may)));
            assertEquals(!printed, scn.LSCardPlayAvailable(scn.GetLSCard("warRoom")));
            assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("chambers")));
        }
    }

    @Test
    public void TheForceIsStrongInMyFamilySetSixteenAnakinIsDeployMinusOneOnlySinceTheErrata() {
        var scn = scenario("217_50o", "anakin", "216_21");
        start(scn, MY_FATHER_HAS_IT, "anakin");
        assertEquals(8, scn.GetDeployCost(scn.GetLSCard("anakin")));
        scn = scenario("217_50o1", "anakin", "216_21");
        start(scn, MY_FATHER_HAS_IT);
        assertEquals(7, scn.GetDeployCost(scn.GetLSCard("anakin")));
    }

    @Test
    public void TheForceIsStrongInMyFamilyOlderTextsDoNotProtectYourLightsabers() {
        for (String id : List.of("217_50o", "217_50o1", "217_50")) {
            var scn = scenario(id);
            start(scn, I_HAVE_IT);
            scn.MoveLocationToTable(scn.GetLSCard("dunes"));
            scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
            scn.MoveCardsToDSHand(scn.GetDSCard("levitation"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetLSCard("dunes"));
            assertEquals(id, !id.equals("217_50"), offeredBefore(scn, DS, scn.GetDSCard("levitation"), "teal", scn::AwaitingLSWeaponsSegmentActions));
        }
    }
}
