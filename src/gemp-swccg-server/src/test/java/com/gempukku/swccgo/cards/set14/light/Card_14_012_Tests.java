package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("general", "14_12");
                    put("warrior1", "12_7");
                    put("warrior2", "12_7");
                    put("battleplains", "12_79");
                    put("threepio", "1_5");
                    put("looking", "8_64");
                    put("luke", "1_19");
                    put("jawa", "1_12");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void GunganGeneralStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("general").getBlueprint();

        assertEquals("Gungan General", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.GUNGAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
        }});
    }

    /** Deploys the General to the given site. Returns the Force used. */
    private int DeployTo(VirtualTableScenario scn, PhysicalCardImpl site) {
        var general = scn.GetLSCard("general");
        scn.MoveCardsToLSHand(general);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(general);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, general);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void GunganGeneralDeploysForOneLessToNaboo() {
        var scn = GetScenario();
        var battleplains = scn.GetLSCard("battleplains");

        scn.StartGame();
        scn.MoveLocationToTable(battleplains);
        assertEquals(1, DeployTo(scn, battleplains));
    }

    @Test
    public void GunganGeneralDeploysAtNormalCostToAnotherPlanet() {
        var scn = GetScenario();
        var battleplains = scn.GetLSCard("battleplains");

        scn.StartGame();
        scn.MoveLocationToTable(battleplains);
        assertEquals(2, DeployTo(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void GunganGeneralAddsTwoToForfeitOfYourGungansAtSameSite() {
        var scn = GetScenario();
        //test1: every Gungan at his site, himself included
        //test2: not another alien, not a Gungan at another site
        var general = scn.GetLSCard("general");
        var warrior1 = scn.GetLSCard("warrior1");
        var warrior2 = scn.GetLSCard("warrior2");
        var jawa = scn.GetLSCard("jawa");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), general, warrior1, jawa);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior2);
        assertEquals(3 + 2, scn.GetForfeit(warrior1)); //test1
        assertEquals(4 + 2, scn.GetForfeit(general));
        assertEquals(1, scn.GetForfeit(jawa)); //test2
        assertEquals(3, scn.GetForfeit(warrior2));
    }

    /** Light Side draws battle destiny against Vader, with the General in the battle or not. */
    private void DrawBattleDestiny(VirtualTableScenario scn, boolean generalInBattle, PhysicalCardImpl... destinies) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("threepio"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(generalInBattle ? site : scn.GetLSStartingLocation(), scn.GetLSCard("general"));
        scn.MoveCardsToLSHand(scn.GetLSCard("looking"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.MoveCardsToTopOfLSReserveDeck(destinies);
        if (destinies.length == 2) {
            scn.LSPlayCard(scn.GetLSCard("looking"), "Add one battle destiny");
            scn.PassAllResponses();
        }
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSExpectDecision("DESTINY_DRAWN");
        scn.DSPass();
    }

    @Test
    public void GunganGeneralMayTakeGunganJustDrawnForBattleDestinyIntoHand() {
        var scn = GetScenario();
        //test1: into hand, and it still counts as destiny
        var general = scn.GetLSCard("general");
        var warrior1 = scn.GetLSCard("warrior1");

        DrawBattleDestiny(scn, true, warrior1);
        scn.LSUseCardAction(general, "Take destiny card into hand");
        scn.PassAllResponses();
        assertInHand(warrior1); //test1
        assertEquals(3, scn.GetLSTotalDestiny());
    }

    @Test
    public void GunganGeneralMayLeaveGunganJustDrawnForBattleDestiny() {
        var scn = GetScenario();
        var general = scn.GetLSCard("general");
        var warrior1 = scn.GetLSCard("warrior1");

        DrawBattleDestiny(scn, true, warrior1);
        assertTrue(scn.LSCardActionAvailable(general, "Take destiny card into hand"));
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, warrior1);
    }

    @Test
    public void GunganGeneralMayTakeOnlyOneGunganDrawnForBattleDestinyInSameBattle() {
        var scn = GetScenario();
        var general = scn.GetLSCard("general");
        var warrior1 = scn.GetLSCard("warrior1");
        var warrior2 = scn.GetLSCard("warrior2");

        DrawBattleDestiny(scn, true, warrior1, warrior2);
        scn.LSUseCardAction(general, "Take destiny card into hand");
        scn.PassResponses("PUT_TO_HAND_FROM_OFF_TABLE");
        scn.PassResponses("DESTINY_DRAWN");
        scn.PassResponses("COMPLETE_DESTINY_DRAW");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSExpectDecision("DESTINY_DRAWN");
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(general, "Take destiny card into hand"));
        scn.PassAllResponses();
        assertEquals(1, List.of(warrior1, warrior2).stream().filter(warrior -> warrior.getZone() == Zone.HAND).count());
        assertEquals(3 + 3, scn.GetLSTotalDestiny());
    }

    @Test
    public void GunganGeneralCannotTakeAnotherCardDrawnForBattleDestinyIntoHand() {
        var scn = GetScenario();
        var general = scn.GetLSCard("general");
        var jawa = scn.GetLSCard("jawa");

        DrawBattleDestiny(scn, true, jawa);
        scn.LSExpectDecision("DESTINY_DRAWN");
        assertFalse(scn.LSCardActionAvailable(general));
    }

    @Test
    public void GunganGeneralCannotTakeGunganIntoHandWhileNotInTheBattle() {
        var scn = GetScenario();
        var general = scn.GetLSCard("general");
        var warrior1 = scn.GetLSCard("warrior1");

        DrawBattleDestiny(scn, false, warrior1);
        scn.LSExpectDecision("DESTINY_DRAWN");
        assertFalse(scn.LSCardActionAvailable(general));
    }
}
