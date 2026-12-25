package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tatooine: Mos Espa (V) */
public class Card_221_075_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "221_75"); // Tatooine: Mos Espa
                    put("luke", "1_19"); // Luke Skywalker
                    put("planet", "221_44"); // A Remote Planet
                    put("credits", "12_42"); // Credits Will Do Fine
                    put("other", "13_2"); // A Remote Planet
                }},
                new HashMap<>() {{
                    put("espa", "11_93"); // Tatooine: Mos Espa
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TatooineMosEspaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tatooine: Mos Espa", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.VIRTUAL_SET_21);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        assertEquals(List.of(1, 2), List.of(card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TatooineMosEspaDeploysTatooineARemotePlanetHereWhileYouOccupy() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("credits"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetLSCard("planet"), scn.GetLSCard("other"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Remote Planet");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("planet"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("card"), scn.GetLSCard("planet")));
    }

    @Test
    public void TatooineMosEspaMayNotDeployARemotePlanetWithoutOccupying() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("credits"));
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetLSCard("planet"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Remote Planet"));
    }

    private float GetDarkForceGeneration(boolean converted) {
        var scn = GetScenario();
        scn.StartGame();
        if (converted) scn.MoveLocationToTable(scn.GetDSCard("espa"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), scn.DS);
    }

    @Test
    public void TatooineMosEspaAddsTwoToDarkSideForceGenerationWhileMosEspaConverted() {
        assertEquals(GetDarkForceGeneration(false) + 2, GetDarkForceGeneration(true), 0.001);
    }
}
