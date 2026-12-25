package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertTrue;

public class Card_13_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_35");
                    put("luke", "1_19");
                    put("saber", "1_155");
                }},
                new HashMap<>() {{
                    put("levitation", "5_160");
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
    public void OnlyJediCarryThatWeaponStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Only Jedi Carry That Weapon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Vader tries to steal Luke's Lightsaber with Weapon Levitation; the destiny drawn is given. */
    private VirtualTableScenario Steal(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("levitation"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        if (scn.LSDecisionAvailable("BATTLE_INITIATED"))
            scn.LSPass();
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("levitation"));
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("saber")))
            scn.DSChooseCard(scn.GetLSCard("saber"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void OnlyJediCarryThatWeaponLetsWeaponBeStolenWhenDestinyPlusOneIsGreaterThanAbility() {
        var scn = Steal(4);
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetLSCard("saber")));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("levitation"));
    }

    @Test
    public void OnlyJediCarryThatWeaponStopsStealingAndPlacesStealingCardOutOfPlay() {
        var scn = Steal(3);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("saber")));
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("levitation"));
    }
}
