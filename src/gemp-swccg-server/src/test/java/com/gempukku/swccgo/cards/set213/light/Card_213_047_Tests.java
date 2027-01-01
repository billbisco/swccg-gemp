package com.gempukku.swccgo.cards.set213.light;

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
import static org.junit.Assert.assertTrue;

public class Card_213_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "213_47");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("jabba", "6_109");
                    put("alien", "6_121");
                    put("tk", "1_194");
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
    public void MeditationVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Meditation", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_13);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void MeditationVReducesPowerOfOpponentsAliensHereAndForfeitOfLeader() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("jabba"), scn.GetDSCard("alien"), scn.GetDSCard("tk"));
        int jabba = scn.GetPower(scn.GetDSCard("jabba"));
        int alien = scn.GetPower(scn.GetDSCard("alien"));
        int tk = scn.GetPower(scn.GetDSCard("tk"));
        float leader = scn.game().getModifiersQuerying().getForfeit(scn.gameState(), scn.GetDSCard("jabba"));
        float other = scn.game().getModifiersQuerying().getForfeit(scn.gameState(), scn.GetDSCard("alien"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
        assertEquals(jabba - 1, scn.GetPower(scn.GetDSCard("jabba")));
        assertEquals(alien - 1, scn.GetPower(scn.GetDSCard("alien")));
        assertEquals(tk, scn.GetPower(scn.GetDSCard("tk")));
        assertEquals(leader - 2, scn.game().getModifiersQuerying().getForfeit(scn.gameState(), scn.GetDSCard("jabba")), scn.epsilon);
        assertEquals(other, scn.game().getModifiersQuerying().getForfeit(scn.gameState(), scn.GetDSCard("alien")), scn.epsilon);
    }

    @Test
    public void MeditationVMayAddBattleDestinyOnlyIfOpponentHasMoreCharacters() {
        for (boolean more : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("tk"));
            if (more)
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
            scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(more, scn.LSCardActionAvailable(scn.GetLSCard("card")));
        }
    }

    @Test
    public void MeditationVIsLostAtEndOfBattleAfterAddingBattleDestiny() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("tk"), scn.GetDSCard("alien"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int before = scn.GetLSBattleDestinyCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(before + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void MeditationVDeploysOnYourCharacterOfAbilityMoreThanThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("rebel")));
    }
}
