package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1108_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("howl", "1108_10");
                    put("obiwan", "1_21");
                    put("luke", "1_19");
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.DeclineLSStartingInterrupt,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void KraytDragonHowlStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("howl").getBlueprint();
        assertEquals("Krayt Dragon Howl", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private VirtualTableScenario ControlPhase(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(character));
        scn.MoveCardsToLSHand(scn.GetLSCard("howl"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    private void ActivateWithHowl(int amount) {
        var scn = ControlPhase("obiwan");
        var howl = scn.GetLSCard("howl");
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(howl, "Activate");
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetChoiceMax());
        scn.LSDecided(amount);
        scn.PassAllResponses();
        assertEquals(force + amount, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, howl);
    }

    @Test
    public void KraytDragonHowlActivatesThreeForceWithObiWanOnTable() {
        ActivateWithHowl(3);
    }

    @Test
    public void KraytDragonHowlMayActivateFewerThanThree() {
        ActivateWithHowl(1);
    }

    @Test
    public void KraytDragonHowlNeedsObiWanOnTableToActivate() {
        var scn = ControlPhase("luke");
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("howl")));
    }

    static final StartingSetup PlayHowl = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>();
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSExpectDecision("starting interrupt");
            scn.LSChooseCard(scn.GetLSCard("howl"));
            scn.PassAllResponses();
        }
    };

    static final StartingSetup Outside = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("plan", "14_52");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario StartWithHowl(boolean restrictingObjective) {
        var start = new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return StartingSetup.DefaultLSGroundLocation.Cards();
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                if (restrictingObjective)
                    scn.MoveCardsToLSSideOfTable(scn.GetLSCard("plan"));
                StartingSetup.DefaultLSGroundLocation.Setup(scn);
            }
        };
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("howl", "1108_10");
                    put("obiwan", "1_21");
                    put("saber", "1_157");
                }},
                new HashMap<>(),
                20, 20,
                start,
                StartingSetup.DefaultDSGroundLocation,
                PlayHowl,
                StartingSetup.NoDSStartingInterrupts,
                Outside,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
        scn.StartGame(false);
        return scn;
    }

    @Test
    public void KraytDragonHowlStartsObiWanWithHisMatchingWeaponAndThreeCardHand() {
        var scn = StartWithHowl(false);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("obiwan"), scn.GetLSCard("saber")));
        assertInHand(scn.GetLSCard("howl"));
        assertEquals(4, scn.GetLSHandCount());
    }

    @Test
    public void KraytDragonHowlIgnoresObjectiveDeploymentRestrictions() {
        var scn = StartWithHowl(true);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
    }
}
