package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Admiral Motti (V) */
public class Card_200_073_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "200_73"); // Admiral Motti
                    put("devastator", "1_301"); // Devastator
                    put("victory", "1_302"); // Imperial-Class Star Destroyer
                    put("kuat", "7_286"); // Kuat
                    put("yards", "7_232"); // Kuat Drive Yards
                    put("yardsV", "200_111"); // Kuat Drive Yards
                    put("senate", "12_167"); // Coruscant: Galactic Senate
                    put("tie", "1_306"); // Vader's Custom TIE
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AdmiralMottiVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Admiral Motti", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.ADMIRAL);
            add(Keyword.COMMANDER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.MOTTI);
        }});
    }

    @Test
    public void AdmiralMottiVAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kuat"));
        scn.MoveCardsToLocation(scn.GetDSCard("kuat"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("card"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("tie"))); // the starship has power 2
    }

    @Test
    public void AdmiralMottiVAddsTwoToPowerAndOneToImmunityOfUniqueStarDestroyersUnlessSenateOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kuat"));
        scn.MoveCardsToLocation(scn.GetDSCard("kuat"), scn.GetDSCard("devastator"), scn.GetDSCard("victory"));
        scn.ApplyAdHocModifier(new ImmuneToAttritionLessThanModifier(scn.GetDSCard("devastator"), 4));
        int power = scn.GetPower(scn.GetDSCard("devastator"));
        int other = scn.GetPower(scn.GetDSCard("victory"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("devastator")));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("devastator")), VirtualTableScenario.epsilon);
        assertEquals(other, scn.GetPower(scn.GetDSCard("victory")));
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        assertEquals(power, scn.GetPower(scn.GetDSCard("devastator")));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("devastator")), VirtualTableScenario.epsilon);
    }

    @Test
    public void AdmiralMottiVMakesKuatDriveYardsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kuat"));
        scn.AttachCardsTo(scn.GetDSCard("kuat"), scn.GetDSCard("yards"));
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetDSCard("yards"), Title.Alter));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetDSCard("yards"), Title.Alter));
    }

    @Test
    public void AdmiralMottiVDeploysKuatDriveYardsOfOtherSetFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kuat"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("yards"), scn.GetDSCard("yardsV"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Deploy Kuat Drive Yards");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("yards"));
        scn.PassAllResponses();
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("kuat"), scn.GetDSCard("yards")));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
