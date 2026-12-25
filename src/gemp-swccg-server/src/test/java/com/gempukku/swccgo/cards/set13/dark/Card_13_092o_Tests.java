package com.gempukku.swccgo.cards.set13.dark;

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

public class Card_13_092o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("guard", "13_92o");
                    put("chamber", "6_162");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void ThokAndThugPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("guard").getBlueprint();

        assertEquals("Thok & Thug", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.MAINTENANCE);
            add(Icon.WARRIOR);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUARD);
        }});
    }

    @Test
    public void ThokAndThugPrintedDeploysForTwoLessToJabbasPalaceSite() {
        for (boolean palace : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("chamber"));
            scn.MoveCardsToDSHand(scn.GetDSCard("guard"));
            scn.EnsureDSForcePile(6);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCardAndPassResponses(scn.GetDSCard("guard"), palace ? scn.GetDSCard("chamber") : scn.GetDSStartingLocation());
            int printed = scn.GetDSCard("guard").getBlueprint().getDeployCost().intValue();
            assertEquals(force - printed + (palace ? 2 : 0), scn.GetDSForcePileCount());
        }
    }

    /** Light Side initiates a battle against the guard and Dark Side uses the given Force (0 declines). */
    @Test
    public void ThokAndThugPrintedAddsTwiceForceUsedToPowerWhenOpponentInitiatesBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("guard"), scn.GetLSCard("luke"), scn.GetLSCard("rebel"));
        scn.SkipToPhase(Phase.BATTLE);
        int power = scn.GetPower(scn.GetDSCard("guard"));
        int force = scn.GetDSForcePileCount();
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 6 && !(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("guard"))); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("guard"));
        assertEquals("2", scn.DSGetADParam("max")[0]);
        scn.DSDecided(2);
        scn.PassAllResponses();
        assertEquals(power + 4, scn.GetPower(scn.GetDSCard("guard")));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }
}
