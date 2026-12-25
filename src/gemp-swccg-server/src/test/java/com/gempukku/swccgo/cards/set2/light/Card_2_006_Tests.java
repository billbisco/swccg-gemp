package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_2_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corellian", "2_6");
                    put("luke", "1_19");
                    put("rifle", "1_153");
                    put("rifle2", "1_153");
                    put("trooper", "1_28");
                    put("wolfman", "1_30");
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
    public void CorellianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("corellian").getBlueprint();

        assertEquals("Corellian", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.SMUGGLER);
        }});
    }

    @Test
    public void CorellianMakesOneWeaponDeployOneLessOnRebelAtSameSiteOncePerTurn() {
        var scn = GetScenario();
        var corellian = scn.GetLSCard("corellian");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var rifle = scn.GetLSCard("rifle");
        var rifle2 = scn.GetLSCard("rifle2");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, corellian, luke, trooper);
        scn.MoveCardsToLSHand(rifle, rifle2);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();

        //test1: a Blaster Rifle (2 Force) for 1
        scn.LSDeployCard(rifle);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test1

        //test2: the second one is not
        scn.DSPass();
        scn.LSDeployCard(rifle2);
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void CorellianDoesNotHelpNonRebel() {
        var scn = GetScenario();
        var corellian = scn.GetLSCard("corellian");
        var wolfman = scn.GetLSCard("wolfman");
        var rifle = scn.GetLSCard("rifle");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), corellian, wolfman);
        scn.MoveCardsToLSHand(rifle);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(rifle);
        scn.LSChooseCard(wolfman);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }
}
