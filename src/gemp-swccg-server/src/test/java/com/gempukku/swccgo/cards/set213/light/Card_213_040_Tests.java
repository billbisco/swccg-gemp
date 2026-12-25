package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Qui-Gon Jinn, Serene Jedi */
public class Card_213_040_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "213_40");
                    put("meditation", "7_71");
                    put("saber", "11_49");
                    put("trooper", "1_28");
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
    public void QuiGonJinnSereneJediStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Qui-Gon Jinn, Serene Jedi", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.QUIGON);
        }});
    }

    @Test
    public void QuiGonJinnSereneJediDeploysMeditationOnQuiGonFromLostPileOncePerGameAndIsImmuneToAttrition() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("trooper"));
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard("card")));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("meditation"));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        if (scn.LSDecisionAvailable("Choose"))
            scn.LSChooseCard(scn.GetLSCard("meditation"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("card"), scn.GetLSCard("meditation")));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("meditation"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    /** Qui-Gon swings at a stormtrooper, alone or with a Rebel Trooper, then draws battle destiny 3. */
    private int GetTotalDestiny(boolean alone) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"), scn.GetDSCard("guard"));
        if (!alone)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("saber"));
        scn.EnsureLSForcePile(6);
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(alone, scn.game().getModifiersQuerying().getModifiersAffectingCard(scn.game().getGameState(), ModifierType.MAY_NOT_CANCEL_DESTINY_DRAWS, scn.GetLSCard("card")).stream().anyMatch(m -> m.mayNotCancelDestiny(VirtualTableScenario.LS, VirtualTableScenario.DS)));
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("guard"));
        scn.PassAllResponses();
        scn.SkipToDamageSegment(true);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void QuiGonJinnSereneJediAloneAddsOneToTotalBattleDestinyForEachWeaponDestinyDraw() {
        //his lightsaber draws two destiny
        assertEquals(GetTotalDestiny(false) + 2, GetTotalDestiny(true));
    }
}
