package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

/** Anakin Skywalker, Jedi Knight */
public class Card_216_021_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "216_21");
                    put("saber", "210_3");
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void AnakinSkywalkerJediKnightStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Anakin Skywalker, Jedi Knight", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.ANAKIN);
        }});
    }

    @Test
    public void AnakinSkywalkerJediKnightAddsThreeToPowerOfAnythingHePilotsAndIsImmuneToAttritionLessThanSix() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(3 + 3, scn.GetPower(scn.GetLSCard("xwing")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.game().getGameState(), scn.GetLSCard("card")), scn.epsilon);
    }

    @Test
    public void AnakinSkywalkerJediKnightAddsTwoToDefenseValueWhileArmedWithLightsaber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        int defense = scn.GetDefense(scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("saber"));
        assertEquals(defense + 2, scn.GetDefense(scn.GetLSCard("card")));
    }

    @Test
    public void AnakinSkywalkerJediKnightLosesTwoForceToAddOneBattleDestinyOncePerBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"), scn.GetDSCard("guard"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int before = GetDestinies(scn);
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(before + 1, GetDestinies(scn));
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    private int GetDestinies(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.game().getGameState(), scn.LS, false, false);
    }
}
