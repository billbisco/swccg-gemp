package com.gempukku.swccgo.cards.set14.light;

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

import static org.junit.Assert.assertEquals;

/** Royal Naboo Security Officer */
public class Card_14_030_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "14_30"); // Royal Naboo Security Officer
                    put("g2", "14_30"); // Royal Naboo Security Officer
                    put("g3", "14_30"); // Royal Naboo Security Officer
                    put("g4", "14_30"); // Royal Naboo Security Officer
                    put("swamp", "12_80"); // Naboo: Swamp
                    put("plains", "12_79"); // Naboo: Battle Plains
                    put("panaka", "12_2"); // Captain Panaka
                }},
                new HashMap<>() {{
                    put("maul", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RoyalNabooSecurityOfficerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Royal Naboo Security Officer", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.THEED_PALACE);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROYAL_NABOO_SECURITY);
        }});
    }

    @Test
    public void RoyalNabooSecurityOfficerPowerMinusOneWhileNotOnNaboo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(2 - 1, scn.GetPower(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSCard("card"));
        assertEquals(2, scn.GetPower(scn.GetLSCard("card")));
    }

    /** An officer battles at Naboo: Swamp with the other officers at Naboo: Battle Plains. */
    private int GetBattleDestinyWithOthersAtRelatedSite(String... others) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSCard("card"), scn.GetDSCard("maul"));
        for (String other : others)
            scn.MoveCardsToLocation(scn.GetLSCard("plains"), scn.GetLSCard(other));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.LSInitiateBattle(scn.GetLSCard("swamp"));
        scn.PassAllResponses();
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void RoyalNabooSecurityOfficerDrawsOneBattleDestinyWithThreeOthersAtRelatedNabooSites() {
        assertEquals(1, GetBattleDestinyWithOthersAtRelatedSite("g2", "g3", "g4"));
        assertEquals(0, GetBattleDestinyWithOthersAtRelatedSite("g2", "g3"));
        assertEquals(0, GetBattleDestinyWithOthersAtRelatedSite("g2", "g3", "panaka"));
    }
}
