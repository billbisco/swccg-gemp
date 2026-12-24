package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_1_40_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("belt", "1_40");
                    put("luke", "1_19");
                    put("alien", "1_12");
                    put("droid", "2_12");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("dsalien", "1_182");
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
    public void TatooineUtilityBeltStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("belt").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void TatooineUtilityBeltDeploysOnYourRebelOrAlienForOneForce() {
        var scn = GetScenario();
        var belt = scn.GetLSCard("belt");
        var luke = scn.GetLSCard("luke");
        var alien = scn.GetLSCard("alien");
        var droid = scn.GetLSCard("droid");
        var dsalien = scn.GetDSCard("dsalien");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, alien, droid, dsalien);
        scn.MoveCardsToLSHand(belt);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(belt);
        assertTrue(scn.LSHasCardChoicesAvailable(luke, alien));
        assertFalse(scn.LSHasCardChoiceAvailable(droid));
        assertFalse(scn.LSHasCardChoiceAvailable(dsalien));
        scn.LSChooseCard(alien);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(alien, belt));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void TatooineUtilityBeltCannotDeployWithoutForce() {
        var scn = GetScenario();
        var belt = scn.GetLSCard("belt");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToLSHand(belt);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSDeployAvailable(belt));
    }

    @Test
    public void TatooineUtilityBeltAddsTwoToPowerAndForfeitOnTatooineOnly() {
        var scn = GetScenario();
        //test1: only the character wearing it
        //test2: not away from Tatooine
        var belt = scn.GetLSCard("belt");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, leia);
        int leiaPower = scn.GetPower(leia);
        scn.AttachCardsTo(luke, belt);
        assertEquals(3 + 2, scn.GetPower(luke));
        assertEquals(7 + 2, scn.GetForfeit(luke));
        assertEquals(leiaPower, scn.GetPower(leia)); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        assertTrue(scn.IsAttachedTo(luke, belt));
        assertEquals(3, scn.GetPower(luke)); //test2
        assertEquals(7, scn.GetForfeit(luke));
    }
}
