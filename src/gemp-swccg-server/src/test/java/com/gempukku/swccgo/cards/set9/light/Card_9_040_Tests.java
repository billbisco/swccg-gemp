package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

public class Card_9_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("staging", "9_40");
                    put("bay", "7_126");
                    put("cruiser", "9_79");
                    put("liberty", "9_76");
                    put("xwing", "1_146");
                    put("luke", "1_19");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("alter", "1_234");
                    put("vader", "1_168");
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
    public void StagingAreasStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("staging").getBlueprint();

        assertEquals("Staging Areas", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Light Side's Force generation in its next turn with its character at a docking bay, alone or with an enemy. */
    private int ForceGenerated(boolean effect, boolean occupies, boolean contested) {
        var scn = GetScenario();
        var staging = scn.GetLSCard("staging");
        var bay = scn.GetLSCard("bay");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        if (effect)
            scn.MoveCardsToLSSideOfTable(staging);
        if (occupies)
            scn.MoveCardsToLocation(bay, luke);
        if (contested)
            scn.MoveCardsToLocation(bay, trooper);
        scn.SkipToLSTurn();
        return scn.LSActivateMaxForceAndPass();
    }

    @Test
    public void StagingAreasForceGenerationPlusOneAtDockingBayYouOccupyOrPlusTwoIfYouControl() {
        var scn = GetScenario();
        int base = ForceGenerated(false, true, false);
        assertEquals(base + 2, ForceGenerated(true, true, false));
        assertEquals(base + 1, ForceGenerated(true, true, true));
        assertEquals(base, ForceGenerated(true, false, false));
    }

    @Test
    public void StagingAreasYourNonuniqueStarCruisersDeployForOneLessToBattlegroundSystemWithRebelStarship() {
        var scn = GetScenario();
        //test1: Mon Calamari Star Cruiser may not deploy to Kessel without a Rebel starship there
        //test2: with one it may, for 7
        var staging = scn.GetLSCard("staging");
        var cruiser = scn.GetLSCard("cruiser");
        var kessel = scn.GetLSCard("kessel");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLSSideOfTable(staging);
        scn.MoveCardsToLSHand(cruiser);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(cruiser)); //test1
        scn.MoveCardsToLocation(kessel, xwing);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(cruiser);
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertAtLocation(kessel, cruiser); //test2
        assertEquals(force - 7, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void StagingAreasUniqueStarCruiserHasFullDeployCost() {
        var scn = GetScenario();
        var staging = scn.GetLSCard("staging");
        var liberty = scn.GetLSCard("liberty");
        var kessel = scn.GetLSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLSSideOfTable(staging);
        scn.MoveCardsToLSHand(liberty);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(liberty);
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertEquals(force - 8, scn.GetLSForcePileCount());
    }

    @Test
    public void StagingAreasIsImmuneToAlter() {
        var scn = GetScenario();
        var staging = scn.GetLSCard("staging");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSSideOfTable(staging);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
