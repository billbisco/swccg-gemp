package com.gempukku.swccgo.cards.set106.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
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

/** Obsidian Squadron TIE */
public class Card_106_015o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("card", "106_15o");
                    put("bespin", "5_164");
                    put("clouds", "5_174");
                    put("yavin", "1_296");
                    put("cannon", "1_313");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void ObsidianSquadronTIEPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Obsidian Squadron TIE", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.OTSD, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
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
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_LN);
        }});
    }

    @Test
    public void ObsidianSquadronTIEPrintedDeploysOneLessAtCloudSector() {
        assertEquals(4 - 1, GetCost("clouds"));
        assertEquals(4, GetCost("yavin"));
    }

    /** What Dark Side pays to deploy it there. */
    private int GetCost(String location) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        scn.MoveLocationToTable(scn.GetDSCard("clouds"));
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), scn.GetDSCard(location));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void ObsidianSquadronTIEPrintedPermanentPilotAddsTwoToPowerAndPowerIsPlusTwoAtNonUniqueCloudSector() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        scn.MoveLocationToTable(scn.GetDSCard("clouds"));
        scn.MoveCardsToLocation(scn.GetDSCard("bespin"), scn.GetDSCard("card"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSCard("bespin")));
        scn.MoveCardsToLocation(scn.GetDSCard("clouds"), scn.GetDSCard("card"));
        assertEquals(1 + 2 + 2 - 2, scn.GetPower(scn.GetDSCard("card"))); // Clouds itself makes starships power -2
    }

    @Test
    public void ObsidianSquadronTIEPrintedBoostedTIECannonMayDeployHereAndFiresFreeHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), scn.GetDSCard("card"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("cannon"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("cannon"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("card"), scn.GetDSCard("cannon")));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("yavin"));
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
    }
}
