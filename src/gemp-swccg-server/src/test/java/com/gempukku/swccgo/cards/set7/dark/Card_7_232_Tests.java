package com.gempukku.swccgo.cards.set7.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_232_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("yards", "7_232");
                    put("kuat", "7_286");
                    put("destroyer", "1_302");
                    put("destroyer2", "1_302");
                    put("devastator", "1_301");
                    put("executor", "4_167");
                    put("tatooine", "1_289");
                    put("tie", "1_304");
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
    public void KuatDriveYardsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("yards").getBlueprint();

        assertEquals("Kuat Drive Yards", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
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
    }

    @Test
    public void KuatDriveYardsDeploysOnlyOnKuatAndMakesImperialClassStarDestroyersImmune() {
        var scn = GetScenario();
        var yards = scn.GetDSCard("yards");
        var kuat = scn.GetDSCard("kuat");
        var destroyer = scn.GetDSCard("destroyer");
        var tatooine = scn.GetDSCard("tatooine");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(kuat);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer, tie);
        scn.MoveCardsToDSHand(yards);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(yards);
        assertFalse(scn.DSHasCardChoiceAvailable(tatooine));
        scn.DSChooseCard(kuat);
        scn.PassAllResponses();
        assertEquals(kuat, yards.getAttachedTo());
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), destroyer), scn.epsilon);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), tie), scn.epsilon);
    }

    @Test
    public void KuatDriveYardsDeploysImperialClassStarDestroyerThereFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var yards = scn.GetDSCard("yards");
        var kuat = scn.GetDSCard("kuat");
        var destroyer = scn.GetDSCard("destroyer");
        var executor = scn.GetDSCard("executor");

        scn.StartGame();
        scn.MoveLocationToTable(kuat);
        scn.AttachCardsTo(kuat, yards);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(destroyer, executor);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(yards, "Deploy card");
        scn.DSChooseCard(destroyer);
        scn.PassAllResponses();
        assertAtLocation(kuat, destroyer);
        assertEquals(force - 8, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(yards));
    }

    @Test
    public void KuatDriveYardsIsImmuneToAlterOnlyWhileYouOccupyKuat() {
        var scn = GetScenario();
        var yards = scn.GetDSCard("yards");
        var kuat = scn.GetDSCard("kuat");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(kuat);
        scn.AttachCardsTo(kuat, yards);
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), yards, "Alter"));
        scn.MoveCardsToLocation(kuat, destroyer);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), yards, "Alter"));
    }
}
