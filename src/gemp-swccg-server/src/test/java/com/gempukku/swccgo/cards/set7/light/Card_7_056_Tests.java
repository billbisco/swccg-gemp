package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_056_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("effect", "7_56");
                    put("corellia", "2_61");
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("quad", "1_159");
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("destroyer", "1_302");
                }},
                10, 10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CorellianEngineeringCorporationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("effect").getBlueprint();

        assertEquals("Corellian Engineering Corporation", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Only one of the 'Big Three' starship manufacturers to sell primarily to civilians. CEC employees take great delight in calling their highly modifiable designs 'stock'.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private VirtualTableScenario effectAtCorellia() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("corellia"));
        scn.AttachCardsTo(scn.GetLSCard("corellia"), scn.GetLSCard("effect"));
        return scn;
    }

    @Test
    public void CorellianEngineeringCorporationDeploysOnlyOnCorelliaSystem() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        scn.StartGame();
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(effect));
        scn.MoveLocationToTable(scn.GetLSCard("corellia"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(effect);
        System.out.println("NOIF 1 "+(scn.LSDecisionAvailable("Choose where to deploy")));
        if(scn.LSDecisionAvailable("Choose where to deploy"))
            scn.LSChooseCard(scn.GetLSCard("corellia"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("corellia"), effect));
    }

    @Test
    public void CorellianEngineeringCorporationMakesYourFreightersCheaperAndFaster() {
        var scn = effectAtCorellia();
        var falcon = scn.GetLSCard("falcon");
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLSHand(falcon, xwing);
        assertEquals(2, scn.GetDeployCost(falcon));
        assertEquals(2, scn.GetDeployCost(xwing));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), falcon, xwing);
        assertEquals(7, scn.GetHyperspeed(falcon));
        assertEquals(5, scn.GetHyperspeed(xwing));
    }

    @Test
    public void CorellianEngineeringCorporationIsSuspendedWhileOpponentControlsCorellia() {
        var scn = effectAtCorellia();
        var falcon = scn.GetLSCard("falcon");
        scn.MoveCardsToLSHand(falcon);
        scn.MoveCardsToLocation(scn.GetLSCard("corellia"), scn.GetDSCard("destroyer"));
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(3, scn.GetDeployCost(falcon));
        scn.MoveCardsToLocation(scn.GetLSCard("corellia"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(2, scn.GetDeployCost(falcon));
    }

    @Test
    public void CorellianEngineeringCorporationLetsQuadLaserCannonDeployFree() {
        var scn = effectAtCorellia();
        var quad = scn.GetLSCard("quad");
        scn.MoveCardsToLSHand(quad);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("corvette"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(quad);
        scn.LSChooseCard(scn.GetLSCard("corvette"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("corvette"), quad));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    private boolean quadHitsTieDrawing(int destiny) {
        var scn = effectAtCorellia();
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, scn.GetLSCard("corvette"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetLSCard("corvette"), scn.GetLSCard("quad"));
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("quad"));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        return scn.GetDSCard("tie").isHit();
    }

    @Test
    public void CorellianEngineeringCorporationAddsTwoToQuadLaserCannonWeaponDestiny() {
        // TIE Fighter maneuver 3: the cannon itself adds 1 against a starfighter
        assertTrue(quadHitsTieDrawing(1));
        assertFalse(quadHitsTieDrawing(0));
    }
}
