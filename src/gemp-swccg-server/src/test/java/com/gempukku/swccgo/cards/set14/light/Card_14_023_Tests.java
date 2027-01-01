package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Panaka, Protector Of The Queen */
public class Card_14_023_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "14_23"); // Panaka, Protector Of The Queen
                    put("amidala", "12_23"); // Queen Amidala, Ruler Of Naboo
                    put("plains", "12_79"); // Naboo: Battle Plains
                    put("naboo", "12_78"); // Naboo
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PanakaProtectorOfTheQueenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Panaka, Protector Of The Queen", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.ROYAL_NABOO_SECURITY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.PANAKA);
        }});
    }

    @Test
    public void PanakaProtectorOfTheQueenDeploysFreeOnlyToNabooSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(3);
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("card"), scn.GetLSCard("plains"));
        assertAtLocation(scn.GetLSCard("plains"), scn.GetLSCard("card"));
        assertEquals(3, scn.GetLSForcePileCount());
    }

    @Test
    public void PanakaProtectorOfTheQueenCostsFourElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("card"), scn.GetLSStartingLocation());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    /** Dark Side battles Panaka and Amidala with a blaster at the given site. */
    private VirtualTableScenario GetShot(boolean atNaboo) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        var site = atNaboo ? scn.GetLSCard("plains") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetLSCard("amidala"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        return scn;
    }

    @Test
    public void PanakaProtectorOfTheQueenProtectsAmidalaFromWeaponsAtNabooSite() {
        var scn = GetShot(true);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("amidala")));
    }

    @Test
    public void PanakaProtectorOfTheQueenDoesNotProtectAmidalaAwayFromNaboo() {
        var scn = GetShot(false);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("amidala"), scn.GetLSCard("card")));
    }

    @Test
    public void PanakaProtectorOfTheQueenImmuneToAttritionLessThanFiveOnlyOnNaboo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.MoveLocationToTable(scn.GetLSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetLSCard("plains"), scn.GetLSCard("card"));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
    }
}
