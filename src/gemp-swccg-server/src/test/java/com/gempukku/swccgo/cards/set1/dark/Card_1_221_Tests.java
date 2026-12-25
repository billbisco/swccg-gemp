package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_221_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("labria", "1_184");
                    put("tagge", "1_178");
                    put("droid", "1_188");
                    put("card", "1_221");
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
    public void KetMalissStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();
        assertEquals("Ket Maliss", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }


    private VirtualTableScenario deployedOn(String name) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("labria"), scn.GetDSCard("tagge"), scn.GetDSCard("droid"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("card"), name.equals("tagge") ? "Deploy on warrior" : "Deploy on non-warrior");
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("droid"), scn.GetLSCard("luke")));
        scn.DSChooseCard(scn.GetDSCard(name));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard(name), scn.GetDSCard("card")));
        return scn;
    }

    @Test
    public void KetMalissGivesWarriorSkillToNonWarriorWithoutChangingPower() {
        var scn = GetScenario();
        scn = deployedOn("labria");
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("labria"), Icon.WARRIOR));
        assertEquals(1, scn.GetPower(scn.GetDSCard("labria")));
    }

    @Test
    public void KetMalissMakesWarriorPowerPlus1() {
        var scn = GetScenario();
        scn = deployedOn("tagge");
        assertEquals(4, scn.GetPower(scn.GetDSCard("tagge")));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("tagge"), Icon.WARRIOR));
    }
}
