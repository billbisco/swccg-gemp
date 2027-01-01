package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import static org.junit.Assert.assertFalse;

public class Card_14_112_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("hallway", "14_112");
                    put("droid", "14_80");
                    put("tk", "1_194");
                    put("tk2", "14_74");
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
    public void NabooTheedPalaceHallwayDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hallway").getBlueprint();

        assertEquals("Naboo: Theed Palace Hallway", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.THEED_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.THEED_PALACE_SITE);
        }});
    }

    @Test
    public void NabooTheedPalaceHallwayDarkDeploysBattleDroidHereFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hallway"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("droid"), scn.GetDSCard("tk"), scn.GetDSCard("tk2"));
        scn.DSUseCardAction(scn.GetDSCard("hallway"));
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("droid"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("hallway"), scn.GetDSCard("droid"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("tk2"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("hallway")));
    }

    @Test
    public void NabooTheedPalaceHallwayDarkReducesLightSideForceDrainHereByOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hallway"));
        scn.MoveCardsToLocation(scn.GetDSCard("hallway"), scn.GetLSCard("luke"));
        assertEquals(0, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("hallway"), scn.LS), scn.epsilon);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("hallway"), scn.DS), scn.epsilon);
    }
}
