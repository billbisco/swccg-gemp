package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Nute Gunray */
public class Card_210_040_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rex", "200_3");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "210_40");
                    put("dod", "12_110");
                    put("guard", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NuteGunrayVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Nute Gunray", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(Species.NEIMOIDIAN, card.getSpecies());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.GUNRAY);
        }});
    }

    @Test
    public void NuteGunrayVCancelsGameTextOfRepublicCharacterOfAbilityLessThanFourPresentInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("guard"), scn.GetLSCard("rex"), scn.GetLSCard("luke"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.game().getGameState(), scn.GetDSCard("card")), scn.epsilon);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Cancel");
        if (scn.DSDecisionAvailable("Choose character"))
            scn.DSChooseCard(scn.GetLSCard("rex"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("rex").isGameTextCanceled());
        assertFalse(scn.GetLSCard("luke").isGameTextCanceled());
    }

    @Test
    public void NuteGunrayVAddsBattleDestinyOnlyWithYourRepublicOrTradeFederationCharacter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("dod"), scn.GetDSCard("guard"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int before = scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.game().getGameState(), scn.DS, false, false);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(before + 1, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.game().getGameState(), scn.DS, false, false));
    }

    @Test
    public void NuteGunrayVMayNotAddBattleDestinyWithoutSuchCharacter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("guard"), scn.GetLSCard("rex"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Add one battle destiny"));
    }
}
