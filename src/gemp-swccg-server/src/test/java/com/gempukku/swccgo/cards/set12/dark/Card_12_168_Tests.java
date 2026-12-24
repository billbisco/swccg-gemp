package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_168_Tests {

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("malastare", "12_168");
                    put("box", "11_75"); // Watto's Box
                    put("devastator", "1_301");
                }},
                20,
                20,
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
    public void MalastareStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("malastare").getBlueprint();

        assertEquals(Title.Malastare, card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(3, (int) card.getParsec());
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void MalastareLightSideMayUseFourForceToCancelWattosBoxOnTable() {
        var scn = GetScenario();
        var malastare = scn.GetDSCard("malastare");
        var box = scn.GetDSCard("box");

        scn.StartGame();
        scn.MoveLocationToTable(malastare);
        scn.MoveCardsToLocation(malastare, scn.GetLSCard("xwing"));
        scn.MoveCardsToDSSideOfTable(box);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);

        int force = scn.GetLSForcePileCount();
        assertTrue(force >= 4);
        assertTrue(scn.LSCardActionAvailable(malastare, "Cancel"));
        scn.LSUseCardAction(malastare, "Cancel");
        scn.LSChooseCard(box);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, box);
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void MalastareLightSideMayNotCancelWattosBoxWithoutControl() {
        var scn = GetScenario();
        var malastare = scn.GetDSCard("malastare");

        scn.StartGame();
        scn.MoveLocationToTable(malastare);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("box"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);

        assertFalse(scn.LSCardActionAvailable(malastare, "Cancel"));
    }

    @Test
    public void MalastareLightSideMayCancelWattosBoxAsItIsDeployed() {
        var scn = GetScenario();
        var malastare = scn.GetDSCard("malastare");
        var box = scn.GetDSCard("box");

        scn.StartGame();
        scn.MoveLocationToTable(malastare);
        scn.MoveCardsToLocation(malastare, scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(box);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);

        assertTrue(scn.DSCardPlayAvailable(box));
        scn.DSPlayCard(box);
        assertTrue(scn.LSCardActionAvailable(malastare, "Cancel"));
        scn.LSUseCardAction(malastare, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, box);
    }

    @Test
    public void MalastareDarkSideMayDeployWattosBoxDuringControlPhaseOnlyWhileControlling() {
        var scn = GetScenario();
        var malastare = scn.GetDSCard("malastare");
        var box = scn.GetDSCard("box");

        scn.StartGame();
        scn.MoveLocationToTable(malastare);
        scn.MoveCardsToDSHand(box);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(box));

        scn.SkipToDSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLocation(malastare, scn.GetDSCard("devastator"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(box));
        scn.DSPlayCard(box);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, box);
    }
}
