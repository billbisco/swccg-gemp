package com.gempukku.swccgo.cards.set106.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_106_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("tie", "106_15");
                    put("cannon", "1_313");
                    put("bespin", "5_164");
                    put("clouds", "5_174");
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
    public void ObsidianSquadronTIEStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tie").getBlueprint();

        assertEquals("Obsidian Squadron TIE", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.OTSD, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PREMIUM);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
            add(Keyword.OBSIDIAN_SQUADRON);
        }});
    }

    @Test
    public void ObsidianSquadronTIEDeploysOneLessAndHasTwoMorePowerAtNonuniqueCloudSector() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        var bespin = scn.GetDSCard("bespin");
        var clouds = scn.GetDSCard("clouds");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(clouds);
        scn.MoveCardsToDSHand(tie);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(4);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(tie);
        scn.DSChooseCard(clouds);
        scn.PassAllResponses();
        assertAtLocation(clouds, tie);
        assertEquals(force - 3, scn.GetDSForcePileCount());
        //test1: 1, +2 from its permanent pilot, +2 at the sector, and Clouds makes starships power -2
        assertEquals(3, scn.GetPower(tie)); //test1

        //test2: at a system only the pilot adds
        scn.MoveCardsToLocation(bespin, tie);
        assertEquals(3, scn.GetPower(tie)); //test2
        assertEquals(2, scn.GetDSAbilityAtLocation(bespin));
    }

    @Test
    public void ObsidianSquadronTIEDeploysForFourAtSystem() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToDSHand(tie);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(4);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(tie);
        scn.DSChooseCard(bespin);
        scn.PassAllResponses();
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    @Test
    public void ObsidianSquadronTIECarriesBoostedTIECannonAndFiresItForFree() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        var cannon = scn.GetDSCard("cannon");
        var bespin = scn.GetDSCard("bespin");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, tie, xwing);
        scn.MoveCardsToDSHand(cannon);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(cannon);
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(tie, cannon));

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(bespin);
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertTrue(xwing.isHit());
        assertEquals(force, scn.GetDSForcePileCount());
    }
}
