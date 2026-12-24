package com.gempukku.swccgo.cards.set7.light;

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

public class Card_7_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "7_51");
                    put("warroom", "1_139");
                    put("jungle", "7_122");
                    put("dantooine", "1_122");
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("courage", "1_119");
                    put("blastdoor", "2_45");
                    put("leader", "2_18");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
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
    public void Yavin4TrooperStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("trooper").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.TROOPER);
        }});
    }

    /** The generic Jungle is on Dantooine. */
    private void JungleOnDantooine(VirtualTableScenario scn) {
        var jungle = scn.GetLSCard("jungle");
        var dantooine = scn.GetLSCard("dantooine");
        scn.MoveLocationToTable(dantooine);
        var placement = scn.gameState().getLocationPlacement(scn.game(), jungle, null, null).stream()
                .filter(x -> Title.Dantooine.equals(x.getParentSystem())).findFirst().orElseThrow();
        scn.MoveLocationToTable(jungle, placement);
        assertEquals(Title.Dantooine, jungle.getPartOfSystem());
    }

    @Test
    public void Yavin4TrooperDeploysOnlyToYavin4SiteOrAnyJungle() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var warroom = scn.GetLSCard("warroom");
        var jungle = scn.GetLSCard("jungle");
        var leader = scn.GetLSCard("leader");
        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        JungleOnDantooine(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leader);
        scn.MoveCardsToLSHand(trooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(trooper);
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSStartingLocation(), scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoicesAvailable(warroom, jungle));
        scn.LSChooseCard(jungle);
        scn.PassAllResponses();
        assertAtLocation(jungle, trooper);
    }

    @Test
    public void Yavin4TrooperIsPowerMinusOneWhenNotAtAYavin4Site() {
        var scn = GetScenario();
        //test1: 2 at a Yavin 4 site
        //test2: 1 at a jungle of another planet
        //test3: 1 at any other site
        var trooper = scn.GetLSCard("trooper");
        var warroom = scn.GetLSCard("warroom");
        var jungle = scn.GetLSCard("jungle");
        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        JungleOnDantooine(scn);
        scn.MoveCardsToLocation(warroom, trooper);
        assertEquals(2, scn.GetPower(trooper)); //test1
        scn.MoveCardsToLocation(jungle, trooper);
        assertEquals(2 - 1, scn.GetPower(trooper)); //test2
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        assertEquals(2 - 1, scn.GetPower(trooper)); //test3
    }

    @Test
    public void Yavin4TrooperIsForfeitPlusTwoWhenPresentWithARebelLeader() {
        var scn = GetScenario();
        //test1: not with Luke, who is no leader, nor with a leader at another site
        //test2: +2 with Leia, and no more with two leaders
        var trooper = scn.GetLSCard("trooper");
        var warroom = scn.GetLSCard("warroom");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var leader = scn.GetLSCard("leader");
        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        scn.MoveCardsToLocation(warroom, trooper, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        assertEquals(3, scn.GetForfeit(trooper)); //test1
        scn.MoveCardsToLocation(warroom, leia);
        assertEquals(3 + 2, scn.GetForfeit(trooper)); //test2
    }

    /** Dark Side battles at the site and Light Side, asked for the first time, plays Blast The Door, Kid!. */
    private void LSPlaysBlastTheDoorKidInBattleAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var blastdoor = scn.GetLSCard("blastdoor");
        scn.MoveCardsToLSHand(blastdoor);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(blastdoor));
        scn.LSPlayCard(blastdoor);
        scn.PassAllResponses();
    }

    /** Dark Side battles at the site and Light Side plays Warrior's Courage in the weapons segment. */
    private void LSPlaysWarriorsCourageInBattleAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var courage = scn.GetLSCard("courage");
        scn.MoveCardsToLSHand(courage);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPass();
        scn.LSPlayCard(courage);
        scn.PassAllResponses();
    }

    @Test
    public void Yavin4TrooperMakesWarriorsCouragePlayedAtSameSiteAUsedInterrupt() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var courage = scn.GetLSCard("courage");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, trooper, stormtrooper);
        LSPlaysWarriorsCourageInBattleAt(scn, site);
        assertInZone(Zone.USED_PILE, courage);
    }

    @Test
    public void Yavin4TrooperDoesNotAffectWarriorsCouragePlayedAtAnotherSite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var courage = scn.GetLSCard("courage");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.MoveCardsToLocation(site, luke, stormtrooper);
        LSPlaysWarriorsCourageInBattleAt(scn, site);
        assertInZone(Zone.LOST_PILE, courage);
    }

    @Test
    public void Yavin4TrooperMakesBlastTheDoorKidPlayedAtSameSiteAUsedInterrupt() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var blastdoor = scn.GetLSCard("blastdoor");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, trooper, luke, vader, stormtrooper);
        LSPlaysBlastTheDoorKidInBattleAt(scn, site);
        assertInZone(Zone.USED_PILE, blastdoor);
    }

    @Test
    public void Yavin4TrooperDoesNotAffectBlastTheDoorKidPlayedAtAnotherSite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var blastdoor = scn.GetLSCard("blastdoor");
        var luke = scn.GetLSCard("luke");
        var leader = scn.GetLSCard("leader");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        scn.MoveCardsToLocation(site, luke, leader, vader, stormtrooper);
        LSPlaysBlastTheDoorKidInBattleAt(scn, site);
        assertInZone(Zone.LOST_PILE, blastdoor);
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }
}
