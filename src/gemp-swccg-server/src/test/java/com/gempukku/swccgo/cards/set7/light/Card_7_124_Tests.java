package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_7_124_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("roche", "7_124");
                    put("bigOne", "4_82");
                    put("cave", "4_83");
                    put("xwing", "1_146");
                    put("sanctuary", "4_17");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("obsidian", "5_176");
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
    public void RocheStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("roche").getBlueprint();

        assertEquals("Roche", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RocheDarkSideForceDrainIsOneLess() {
        var scn = GetScenario();
        var roche = scn.GetLSCard("roche");
        var xwing = scn.GetLSCard("xwing");
        var obsidian = scn.GetDSCard("obsidian");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        scn.MoveCardsToLocation(roche, obsidian);
        assertEquals(0, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), roche, scn.DS), scn.epsilon);
        scn.MoveCardsToDSHand(obsidian);
        scn.MoveCardsToLocation(roche, xwing);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), roche, scn.LS), scn.epsilon);
    }

    @Test
    public void RocheLightSideDeploysBigOneFromReserveDeck() {
        var scn = GetScenario();
        var roche = scn.GetLSCard("roche");
        var bigOne = scn.GetLSCard("bigOne");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(bigOne);
        scn.LSUseCardAction(roche, "Deploy Big One");
        scn.LSChooseCard(bigOne);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, bigOne);
    }

    @Test
    public void RocheDarkSideControllingCancelsAsteroidSanctuaryAtRelatedSector() {
        var scn = GetScenario();
        var roche = scn.GetLSCard("roche");
        var bigOne = scn.GetLSCard("bigOne");
        var sanctuary = scn.GetLSCard("sanctuary");
        var obsidian = scn.GetDSCard("obsidian");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        scn.MoveLocationToTable(bigOne);
        scn.AttachCardsTo(bigOne, sanctuary);
        scn.MoveCardsToLocation(roche, obsidian);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PassAllResponses();
        System.out.println("DBG " + sanctuary.getZone() + bigOne.getPartOfSystem());
        assertInZone(Zone.TOP_OF_LOST_PILE, sanctuary);
    }
}
