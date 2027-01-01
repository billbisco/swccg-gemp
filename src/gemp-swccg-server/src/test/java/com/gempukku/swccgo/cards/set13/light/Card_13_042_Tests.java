package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Sio Bibble */
public class Card_13_042_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_42"); // Sio Bibble
                    put("amidala", "14_25"); // Queen Amidala
                    put("kirsch", "14_17"); // Lieutenant Rya Kirsch
                    put("han", "1_11"); // Han Solo
                    put("hall", "14_51"); // Naboo: Theed Palace Hallway
                    put("throne", "12_83"); // Naboo: Theed Palace Throne Room
                    put("rushing", "14_8"); // Corporal Rushing
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SioBibbleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Sio Bibble", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPolitics(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Naboo: Theed Palace Hallway and Throne Room are next to each other. */
    private VirtualTableScenario GetNabooScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hall"));
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("hall"), scn.GetLSCard("throne")));
        return scn;
    }

    @Test
    public void SioBibbleHasTheOrderAgenda() {
        var scn = GetNabooScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("hall"), scn.GetLSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().hasAgenda(scn.gameState(), scn.GetLSCard("card"), com.gempukku.swccgo.common.Agenda.ORDER));
    }

    /** The Force activated on your turn while Sio Bibble is at the Hallway and Amidala is there or at the Throne Room. */
    private int GetForceActivated(boolean amidalaAtSameSite) {
        var scn = GetNabooScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("hall"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(amidalaAtSameSite ? scn.GetLSCard("hall") : scn.GetLSCard("throne"), scn.GetLSCard("amidala"));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        return scn.LSActivateMaxForceAndPass();
    }

    @Test
    public void SioBibbleYourForceGenerationIsPlusTwoAtSameSiteAsAmidala() {
        assertEquals(GetForceActivated(false) + 2, GetForceActivated(true));
    }

    private int GetForceDrainNextTo(boolean sioAdjacent, boolean light) {
        var scn = GetNabooScenario();
        var throne = scn.GetLSCard("throne");
        scn.MoveCardsToLocation(sioAdjacent ? scn.GetLSCard("hall") : scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        if (light) {
            scn.MoveCardsToLocation(throne, scn.GetLSCard("han"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(throne);
        } else {
            scn.MoveCardsToLocation(throne, scn.GetDSCard("vader"));
            scn.SkipToDSTurn(Phase.CONTROL);
            if (!scn.DSForceDrainAvailable(throne))
                return 0;
            scn.DSForceDrainAt(throne);
        }
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void SioBibbleSubtractsOneFromOpponentsForceDrainsAtAdjacentSitesWhileOnNaboo() {
        assertEquals(2, GetForceDrainNextTo(false, false));
        assertEquals(2 - 1, GetForceDrainNextTo(true, false));
        assertEquals(GetForceDrainNextTo(false, true), GetForceDrainNextTo(true, true));
    }

    @Test
    public void SioBibbleYourOtherRepublicCharactersPresentArePowerPlusOneWhileOnNaboo() {
        var scn = GetNabooScenario();
        var sio = scn.GetLSCard("card");
        var kirsch = scn.GetLSCard("kirsch");
        var rushing = scn.GetLSCard("rushing");
        var han = scn.GetLSCard("han");
        var hall = scn.GetLSCard("hall");
        scn.MoveCardsToLocation(hall, kirsch, han);
        scn.MoveCardsToLocation(scn.GetLSCard("throne"), rushing);
        int kirschPower = scn.GetPower(kirsch);
        int rushingPower = scn.GetPower(rushing);
        scn.MoveCardsToLocation(hall, sio);
        assertEquals(kirschPower + 1, scn.GetPower(kirsch));
        assertEquals(rushingPower, scn.GetPower(rushing));
        assertEquals(3, scn.GetPower(han));
        assertEquals(2, scn.GetPower(sio));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), sio, kirsch);
        assertEquals(kirschPower, scn.GetPower(kirsch));
    }
}
