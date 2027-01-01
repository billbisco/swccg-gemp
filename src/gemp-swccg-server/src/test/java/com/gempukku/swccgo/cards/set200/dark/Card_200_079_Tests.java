package com.gempukku.swccgo.cards.set200.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_079_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("speeder", "3_69");
                }},
                new HashMap<>() {{
                    put("dengar", "200_79");
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>() {{
                            put("objective", "10_26");
                        }};
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                    }
                },
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DengarWithBlasterCarbineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dengar").getBlueprint();

        assertEquals("Dengar With Blaster Carbine", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    @Test
    public void DengarWithBlasterCarbineAddsOneBattleDestinyWhileOpponentsReflectionsObjectiveOnTable() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var dengar = scn.GetDSCard("dengar");
        var objective = scn.GetLSCard("objective");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, dengar, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(0, scn.GetDSBattleDestinyCount());
        scn.MoveCardsToLSSideOfTable(objective);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void DengarWithBlasterCarbineFiresTwicePerBattleAndMakesForfeitZeroWhenDestinyPlusOneExceedsDefenseValue() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var speeder = scn.GetLSCard("speeder");
        var dengar = scn.GetDSCard("dengar");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, dengar, luke, speeder);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(dengar, "Fire");
        assertTrue(scn.DSHasCardChoicesAvailable(luke, speeder));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertFalse(luke.isHit());
        scn.LSPass();
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(dengar, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
        assertEquals(0, scn.GetForfeit(luke));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(dengar));
    }
}
