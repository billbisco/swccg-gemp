package com.gempukku.swccgo.cards.set4.light;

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
import static org.junit.Assert.assertTrue;

public class Card_4_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("backpack", "4_12");
                    put("luke", "1_19");
                    put("jawa", "1_12");
                    put("belt", "1_40");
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
    public void LukesBackpackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("backpack").getBlueprint();

        assertEquals("Luke's Backpack", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void LukesBackpackLetsItsWearerUseAnyNumberOfDevicesAndCarryAJawa() {
        var scn = GetScenario();
        var backpack = scn.GetLSCard("backpack");
        var luke = scn.GetLSCard("luke");
        var jawa = scn.GetLSCard("jawa");
        var belt = scn.GetLSCard("belt");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToLSHand(backpack, belt, jawa);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(backpack);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, backpack));
        assertEquals(force, scn.GetLSForcePileCount());

        //test1: another device deploys on him too, and works
        scn.DSPass();
        scn.LSDeployCard(belt);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(5, scn.GetPower(luke)); //test1

        //test2: a Jawa deploys into the backpack
        scn.DSPass();
        scn.LSDeployCard(jawa);
        scn.LSChooseCard(backpack);
        scn.PassAllResponses();
        assertEquals(backpack, jawa.getAttachedTo()); //test2
    }
}
