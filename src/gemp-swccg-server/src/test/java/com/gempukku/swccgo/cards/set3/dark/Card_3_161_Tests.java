package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Probe Droid Laser */
public class Card_3_161_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("atgar", "3_72"); // Atgar Laser Cannon
                }},
                new HashMap<>() {{
                    put("probe", "3_90"); // Probe Droid
                    put("storm", "1_194"); // Stormtrooper
                    put("card", "3_161"); // Probe Droid Laser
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
    public void ProbeDroidLaserStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Probe Droid Laser", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LASER_CANNON);
        }});
    }
    @Test
    public void ProbeDroidLaserDeploysOnYourProbeDroidOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("probe"), scn.GetDSCard("storm"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(scn.GetDSCard("probe"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("probe"), scn.GetDSCard("card")));
    }
    private VirtualTableScenario FireAt(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("probe"), scn.GetDSCard("storm"), scn.GetLSCard("luke"), scn.GetLSCard("atgar"));
        scn.AttachCardsTo(scn.GetDSCard("probe"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }
    @Test
    public void ProbeDroidLaserHitsCharacterIfDestinyIsMoreThanDefenseValue() {
        assertFalse(HitsLuke(4));
        assertTrue(HitsLuke(5));
    }
    private boolean HitsLuke(int destiny) {
        var scn = FireAt("luke", destiny);
        return scn.GetLSCard("luke").isHit();
    }
    @Test
    public void ProbeDroidLaserMakesArtilleryWeaponLostIfDestinyIsMoreThanFive() {
        var scn = FireAt("atgar", 6);
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("atgar")));
        scn = FireAt("atgar", 5);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("atgar"));
    }
}
