package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

/** Daultay Dofine (V) */
public class Card_219_003_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("xwing", "1_146"); // X-wing
                    put("cannon", "7_162"); // X-wing Laser Cannon
                }},
                new HashMap<>() {{
                    put("card", "219_3"); // Daultay Dofine
                    put("tie", "1_306"); // Vader's Custom TIE
                    put("droid", "12_104"); // Destroyer Droid
                    put("droid2", "12_104"); // Destroyer Droid
                    put("naboo", "12_169"); // Naboo
                    put("target", "9_168"); // Scimitar Squadron TIE
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DaultayDofineVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Daultay Dofine", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(Species.NEIMOIDIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAPTAIN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.DOFINE);
        }});
    }

    @Test
    public void DaultayDofineVAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("card"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("tie"))); // the starship has power 2
    }

    @Test
    public void DaultayDofineVAddsOneToTotalBattleDestinyForEachParticipatingDroidThatDidNotFire() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"), scn.GetDSCard("droid2"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(5, scn.game().getModifiersQuerying().getTotalBattleDestiny(scn.gameState(), scn.DS, 3), VirtualTableScenario.epsilon);
        scn.EnsureDSForcePile(1);
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(scn.GetDSCard("droid"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(4, scn.game().getModifiersQuerying().getTotalBattleDestiny(scn.gameState(), scn.DS, 3), VirtualTableScenario.epsilon);
    }

    @Test
    public void DaultayDofineVReducesWeaponDestinyAtSameSystemByOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"), scn.GetDSCard("target"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("cannon"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("naboo"));
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("cannon"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("target"));
        scn.LSDecided(0);
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("target").isHit());
    }
}
