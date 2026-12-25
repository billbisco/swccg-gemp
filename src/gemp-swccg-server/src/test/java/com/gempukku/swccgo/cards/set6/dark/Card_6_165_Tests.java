package com.gempukku.swccgo.cards.set6.dark;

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

public class Card_6_165_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dash", "10_6");
                    put("rebel", "1_28");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("cavern", "6_165");
                    put("bib", "6_98");
                    put("guard", "6_105");
                    put("trooper", "1_194");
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
    public void JabbasPalaceEntranceCavernStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cavern").getBlueprint();

        assertEquals("Jabba's Palace: Entrance Cavern", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JABBAS_PALACE_SITE);
        }});
    }

    @Test
    public void JabbasPalaceEntranceCavernLightSideForceDrainIsOneMoreAndAliensDeployForTwoLessIfYouControl() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var rebel = scn.GetLSCard("rebel");
        var cavern = scn.GetDSCard("cavern");

        scn.StartGame();
        //test1: Force drain 1 + 1; test2: Dash Rendar deploys for 3 - 2; test3: other characters pay in full; test4: not elsewhere
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLocation(cavern, rebel);
        scn.MoveCardsToLSHand(dash);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(cavern);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal()); //test1
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(dash);
        scn.LSChooseCard(cavern);
        scn.PassAllResponses();
        assertAtLocation(cavern, dash);
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void JabbasPalaceEntranceCavernDarkSideBibFortunaDeploysForThreeLess() {
        var scn = GetScenario();
        var cavern = scn.GetDSCard("cavern");
        var bib = scn.GetDSCard("bib");

        scn.StartGame();
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToDSHand(bib);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(bib);
        scn.DSChooseCard(cavern);
        scn.PassAllResponses();
        assertAtLocation(cavern, bib);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void JabbasPalaceEntranceCavernDarkSideForceDrainIsOneMoreWithGamorrean() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var cavern = scn.GetDSCard("cavern");
        var guard = scn.GetDSCard("guard");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        //test1: no Light Side icons and no Gamorrean; test2: with Gamorrean Guard
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLocation(cavern, trooper);
        assertEquals(0, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), cavern, scn.DS), scn.epsilon); //test1
        scn.MoveCardsToLocation(cavern, guard);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), cavern, scn.DS), scn.epsilon); //test2
        scn.MoveCardsToLocation(cavern, leia);
        assertEquals(0, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), cavern, scn.DS), scn.epsilon);
    }
}
