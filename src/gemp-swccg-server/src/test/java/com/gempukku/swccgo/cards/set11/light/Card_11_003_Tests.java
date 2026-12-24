package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("grugnak", "11_3");
                    put("corridor", "7_114");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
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
    public void GrugnakStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("grugnak").getBlueprint();

        assertEquals("Grugnak", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.UGNAUGHT, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Grugnak and Luke are at the site, Light Side has 5 Force in its deploy phase. */
    private void Setup(VirtualTableScenario scn, PhysicalCardImpl site) {
        var grugnak = scn.GetLSCard("grugnak");
        var corridor = scn.GetLSCard("corridor");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(site, grugnak, luke, vader);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
    }

    /** Luke (ability 4) is chosen to go to the North Corridor. */
    private void Relocate(VirtualTableScenario scn) {
        var grugnak = scn.GetLSCard("grugnak");
        var corridor = scn.GetLSCard("corridor");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        Setup(scn, scn.GetLSStartingLocation());
        scn.LSUseCardAction(grugnak, "Relocate a character here to related site");
        assertTrue(scn.LSHasCardChoicesAvailable(luke, grugnak));
        assertTrue(scn.LSHasCardChoiceNotAvailable(vader));
        scn.LSChooseCard(luke);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(corridor);
    }

    @Test
    public void GrugnakUsesForceEqualToAbilityToRelocateYourCharacterAtSameSiteToRelatedSite() {
        var scn = GetScenario();
        var grugnak = scn.GetLSCard("grugnak");
        var corridor = scn.GetLSCard("corridor");
        var luke = scn.GetLSCard("luke");
        //test1: 4 Force used
        //test2: once per deploy phase
        Relocate(scn);
        int force = scn.GetLSForcePileCount();
        scn.LSChoose("Use 4 Force");
        scn.PassAllResponses();
        assertAtLocation(corridor, luke);
        assertEquals(4, force - scn.GetLSForcePileCount()); //test1
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(grugnak, "Relocate")); //test2
    }

    @Test
    public void GrugnakLosesForceEqualToAbilityToRelocateYourCharacter() {
        var scn = GetScenario();
        var corridor = scn.GetLSCard("corridor");
        var luke = scn.GetLSCard("luke");

        Relocate(scn);
        int force = scn.GetLSForcePileCount();
        int lost = scn.GetLSLostPileCount();
        scn.LSChoose("Light Side Player loses 4 Force");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertAtLocation(corridor, luke);
        assertEquals(lost + 4, scn.GetLSLostPileCount());
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void GrugnakCannotRelocateCharacterWhileNotOnCloudCity() {
        var scn = GetScenario();
        var grugnak = scn.GetLSCard("grugnak");

        Setup(scn, scn.GetDSStartingLocation());
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(grugnak, "Relocate"));
    }
}
