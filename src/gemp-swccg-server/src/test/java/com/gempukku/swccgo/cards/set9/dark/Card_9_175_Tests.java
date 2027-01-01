package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** TIE Interceptor */
public class Card_9_175_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("ywing", "1_147"); // Y-wing
                }},
                new HashMap<>() {{
                    put("card", "9_175"); // TIE Interceptor
                    put("system", "1_282"); // Dantooine
                    put("cannons", "9_181"); // SFS L-s7.2 TIE Cannon
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TIEInterceptorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("TIE Interceptor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
        }});
    }

    @Test
    public void TIEInterceptorAddsOneToPowerWhenPresentWithXWing() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("card"), scn.GetLSCard("ywing"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(1, scn.GetDSAbilityAtLocation(scn.GetDSCard("system")));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetLSCard("xwing"));
        assertEquals(3 + 1, scn.GetPower(scn.GetDSCard("card")));
    }

    @Test
    public void TIEInterceptorMayFireOneStarshipWeaponAboardTwiceDuringBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("card"), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("cannons"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("system"));
        for (int i = 0; i < 2; i++) {
            scn.PrepareDSDestiny(0);
            scn.DSUseCardAction(scn.GetDSCard("cannons"), "Fire");
            scn.DSChooseCard(scn.GetLSCard("xwing"));
            scn.PassAllResponses();
            scn.LSPass();
        }
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("cannons"), "Fire"));
    }
}
