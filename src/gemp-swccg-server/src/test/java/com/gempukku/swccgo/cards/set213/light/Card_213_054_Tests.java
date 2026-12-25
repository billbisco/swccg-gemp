package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

public class Card_213_054_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "213_54");
                    put("han", "1_11");
                    put("pistol", "1_154");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("tk", "1_194");
                    put("vader", "1_168");
                    put("fett", "5_91");
                    put("rifle", "1_317");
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
    public void SavareenStandoffStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Savareen Standoff", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SavareenStandoffFiresSmugglersBlasterWhenBattleJustInitiated() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetDSCard("tk"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("pistol"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("pistol"));
        scn.PassResponses("Playing");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("tk"), scn.GetDSCard("vader")));
    }

    @Test
    public void SavareenStandoffAddsTwoToDefenseValueOfSmugglerArmedWithWeaponCard() {
        for (boolean armed : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("rebel"));
            if (armed)
                scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("pistol"));
            scn.MoveCardsToLSHand(scn.GetLSCard("card"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(armed, scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        }
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("pistol"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int defense = scn.GetDefense(scn.GetLSCard("han"));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertEquals(defense + 2, scn.GetDefense(scn.GetLSCard("han")));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(defense, scn.GetDefense(scn.GetLSCard("han")));
    }
}
