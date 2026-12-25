package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_113_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fury", "5_29");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "9_113");
                    put("executor", "4_167");
                    put("comm", "4_159");
                    put("throne", "9_147");
                    put("endorsite", "8_160");
                    put("endor", "8_157");
                    put("saber", "9_178");
                    put("destroyer", "1_302");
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
    public void LordVaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("vader").getBlueprint();

        assertEquals("Lord Vader", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.VADER));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    /** Force used to deploy Lord Vader to the location or starship. */
    private int DeployCostTo(VirtualTableScenario scn, PhysicalCardImpl to) {
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToDSHand(vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(vader);
        scn.DSChooseCard(to);
        if (to == scn.GetDSCard("executor"))
            scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertFalse(scn.GetDSHand().contains(vader));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void LordVaderDeploysForTwoLessToExecutorDeathStarIIAndEndor() {
        var scn = GetScenario();
        //test1: aboard Executor
        //test2: to an Executor site
        //test3: to a Death Star II site
        //test4: to an Endor site
        //test5: elsewhere for 8
        for (var name : new String[] {"executor", "comm", "throne", "endorsite"}) {
            scn = GetScenario();
            var target = scn.GetDSCard(name);
            scn.StartGame();
            if (name.equals("executor") || name.equals("comm")) {
                scn.MoveLocationToTable(scn.GetDSCard("endor"));
                scn.MoveCardsToLocation(scn.GetDSCard("endor"), scn.GetDSCard("executor"));
            }
            if (!name.equals("executor"))
                scn.MoveLocationToTable(target);
            assertEquals(6, DeployCostTo(scn, target)); //test1 test2 test3 test4
        }
        scn = GetScenario();
        scn.StartGame();
        assertEquals(8, DeployCostTo(scn, scn.GetDSStartingLocation())); //test5
    }

    @Test
    public void LordVaderAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var destroyer = scn.GetDSCard("destroyer");
        var endor = scn.GetDSCard("endor");
        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveCardsToLocation(endor, destroyer);
        int power = scn.GetPower(destroyer);
        scn.BoardAsPilot(destroyer, vader);
        assertEquals(power + 3, scn.GetPower(destroyer));
    }

    @Test
    public void LordVaderAddsNothingToPowerAsPassenger() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var destroyer = scn.GetDSCard("destroyer");
        var endor = scn.GetDSCard("endor");
        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveCardsToLocation(endor, destroyer);
        int power = scn.GetPower(destroyer);
        scn.BoardAsPassenger(destroyer, vader);
        assertEquals(power, scn.GetPower(destroyer));
    }

    @Test
    public void LordVaderDefenseValuePlusTwoWhileArmedWithLightsaber() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        assertEquals(6, scn.GetDefense(vader));
        scn.AttachCardsTo(vader, saber);
        assertEquals(8, scn.GetDefense(vader));
    }

    /** Lord Vader fires his lightsaber (two destiny) at Luke Skywalker, whose defense value is 4. */
    private boolean HitsLuke(VirtualTableScenario scn, int first, int second) {
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, luke);
        scn.AttachCardsTo(vader, saber);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(first);
        scn.PrepareDSDestiny(second);
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        return luke.isHit();
    }

    @Test
    public void LordVaderAddsOneToEachOfHisLightsaberWeaponDestinyDraws() {
        var scn = GetScenario();
        //test1: 1 + 2, with 1 added to each draw 5, hits defense value 4
        //test2: 1 + 1, with 1 added to each draw 4, does not
        assertTrue(HitsLuke(scn, 1, 2)); //test1
        assertFalse(HitsLuke(GetScenario(), 1, 1)); //test2
    }

    @Test
    public void LordVaderIsImmuneToUncontrollableFury() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var fury = scn.GetLSCard("fury");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSHand(fury);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(fury));
    }

    /** Dark Side battles; Light Side's one battle destiny is the attrition; must it be satisfied? */
    private boolean MustSatisfyAttrition(VirtualTableScenario scn, int destiny) {
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, luke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PrepareLSDestiny(destiny);
        scn.SkipToDamageSegment(true);
        assertEquals(destiny, scn.GetUnpaidDSAttrition());
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("card from battle to forfeit"));
        return !scn.DSDecisionAvailable("(if desired)");
    }

    @Test
    public void LordVaderIsImmuneToAttritionLessThanSix() {
        var scn = GetScenario();
        assertFalse(MustSatisfyAttrition(scn, 5));
        assertTrue(MustSatisfyAttrition(GetScenario(), 6));
    }
}
