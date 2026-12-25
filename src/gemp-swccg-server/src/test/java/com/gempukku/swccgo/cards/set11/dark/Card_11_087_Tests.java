package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_11_087_Tests {
    private static final StartingSetup DS_STARTING_INTERRUPT = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSChooseCard(scn.GetDSCard("engines"));
            for (int i = 0; i < 40 && !scn.AwaitingDSActivatePhaseActions(); i++) {
                String decider = scn.GetDecidingPlayer();
                var params = scn.GetAwaitingDecisionParams(decider);
                if (decider.equals(VirtualTableScenario.LS) && com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose(scn, decider, scn.GetLSCard("anakin")))
                    scn.LSChooseCard(scn.GetLSCard("anakin"));
                else if (params.containsKey("results")) scn.PlayerDecided(decider, "0");
                else if (params.containsKey("cardId") && params.containsKey("min") && !params.get("min")[0].equals("0")) {
                    int first = params.containsKey("selectable") ? java.util.List.of(params.get("selectable")).indexOf("true") : 0;
                    scn.PlayerDecided(decider, params.get("cardId")[first]);
                } else scn.PlayerPass(decider);
            }
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("anakin", "11_47");
                }},
                new HashMap<>() {{
                    put("engines", "11_87");
                    put("arena", "11_94");
                    put("sebulba", "11_97");
                    put("boonta", "11_79");
                    put("straight", "14_97"); // Fighters Straight Ahead
                    put("belt", "1_207"); // not an Effect
                    put("lost1", "1_194");
                    put("lost2", "1_168");
                    put("kept", "1_317");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, DS_STARTING_INTERRUPT,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void StartYourEnginesStatsAreCorrect() {
        /**
         * Title: Start Your Engines!
         * Side: Dark
         * Type: Interrupt
         * Subtype: LOST_OR_STARTING
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Interrupt, Tatooine, Episode I
         * Set: Tatooine
         * Lore: Podracing is based on ancient contests that utilized animal-drawn carts. Today, Podracing's reputation is known to be incredibly fast and dangerous.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("engines").getBlueprint();

        assertEquals("Start Your Engines!", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Podracing is based on ancient contests that utilized animal-drawn carts. Today, Podracing's reputation is known to be incredibly fast and dangerous.", card.getLore());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }


}
