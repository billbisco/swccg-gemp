package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("brainiac", "2_2");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("bossk", "4_92");
                    put("stormtrooper", "1_194");
                    put("tatooine", "12_175");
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
    public void BrainiacStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("brainiac").getBlueprint();

        assertEquals("Brainiac", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(Math.PI, card.getDestiny(), scn.epsilon);
        assertEquals(Species.SINITEEN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.A_NEW_HOPE);
            add(Icon.NAV_COMPUTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float Power(VirtualTableScenario scn) {
        var brainiac = scn.GetLSCard("brainiac");
        return scn.game().getModifiersQuerying().getPower(scn.gameState(), brainiac);
    }

    @Test
    public void BrainiacPowerIsCalculatedFromHandsAndForceIcons() {
        var scn = GetScenario();
        //test1: the square root of 3 x (3 - 1) + 2 x (dark icons - light icons) + pi
        //test2: two more dark icons
        var brainiac = scn.GetLSCard("brainiac");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var bossk = scn.GetDSCard("bossk");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), brainiac);
        scn.MoveCardsToDSHand(vader, bossk, stormtrooper);
        scn.MoveCardsToLSHand(luke);
        assertEquals(3, scn.GetDSHandCount());
        assertEquals(1, scn.GetLSHandCount());
        int icons = scn.GetDSIconsOnLocation(scn.GetDSStartingLocation()) + scn.GetDSIconsOnLocation(scn.GetLSStartingLocation()) - scn.GetLSIconsOnLocation(scn.GetDSStartingLocation()) - scn.GetLSIconsOnLocation(scn.GetLSStartingLocation());
        assertEquals(Math.sqrt(6 + 2 * icons + Math.PI), Power(scn), 0.001); //test1
        scn.MoveLocationToTable(tatooine);
        assertEquals(Math.sqrt(6 + 2 * (icons + 1) + Math.PI), Power(scn), 0.001); //test2
    }

    @Test
    public void BrainiacPowerIsAtLeastOne() {
        var scn = GetScenario();
        var brainiac = scn.GetLSCard("brainiac");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), brainiac);
        scn.MoveCardsToLSHand(luke, leia, trooper);
        assertEquals(1, Power(scn), 0.001);
    }

    @Test
    public void BrainiacForfeitIsNumberOfCardsInDarkSideHand() {
        var scn = GetScenario();
        var brainiac = scn.GetLSCard("brainiac");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), brainiac);
        scn.MoveCardsToLSHand(luke);
        scn.MoveCardsToDSHand(vader, bossk);
        assertEquals(2, scn.GetForfeit(brainiac));
    }

    @Test
    public void BrainiacDeployCostIsNumberOfCardsInLightSideHandIncludingHimself() {
        var scn = GetScenario();
        var brainiac = scn.GetLSCard("brainiac");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLSHand(brainiac, luke, trooper);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(brainiac);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), brainiac);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }
}
