package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_11_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_40");
                    put("luke", "1_19");
                    put("racer", "11_47");
                    put("arena", "11_44");
                    put("boonta", "11_24");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("attack", "11_81");
                    put("collision", "11_85");
                    put("dsracer", "11_98");
                }},
                15, 15,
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
    public void TooCloseForComfortStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void VaderSwingsAtLuke(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, scn.GetLSCard("luke"));
        scn.AttachCardsTo(vader, scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        System.out.println("DBG " + scn.DescribeDecision(VirtualTableScenario.DS) + scn.DescribeDecision(VirtualTableScenario.LS));
    }

    @Test
    public void TooCloseForComfortUsedMakesOpponentUseTwoForceOrCancelTargeting() {
        var scn = GetScenario();
        VaderSwingsAtLuke(scn);
    }
}
