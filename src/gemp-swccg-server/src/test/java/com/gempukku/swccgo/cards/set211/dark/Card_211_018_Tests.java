package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Coruscant: Private Platform (Docking Bay) */
public class Card_211_018_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28"); // Rebel Trooper
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("card", "211_18"); // Coruscant: Private Platform (Docking Bay)
                    put("trooper", "1_194"); // Stormtrooper
                    put("bay", "12_177"); // Tatooine: Mos Espa Docking Bay
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CoruscantPrivatePlatformDockingBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Coruscant: Private Platform (Docking Bay)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
            add(Icon.VIRTUAL_SET_11);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
    }

    /** Force used for docking bay transit from here to Mos Espa Docking Bay. */
    private int GetForceUsedForTransit(String player, String mover, boolean obiWanPresent) {
        var scn = GetScenario();
        boolean dark = player.equals(scn.DS);
        var card = dark ? scn.GetDSCard(mover) : scn.GetLSCard(mover);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), card);
        if (obiWanPresent)
            scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("obiwan"));
        scn.EnsureDSForcePile(4);
        scn.EnsureLSForcePile(4);
        if (dark)
            scn.SkipToPhase(Phase.MOVE);
        else
            scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.gameState().getForcePile(player).size();
        if (dark) {
            scn.DSUseCardAction(scn.GetDSCard("card"), "Docking bay transit");
            scn.DSChooseCard(scn.GetDSCard("bay"));
            scn.DSChooseCard(card);
        }
        else {
            scn.LSUseCardAction(scn.GetDSCard("card"), "Docking bay transit");
            scn.LSChooseCard(scn.GetDSCard("bay"));
            scn.LSChooseCard(card);
        }
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("bay"), card);
        return force - scn.gameState().getForcePile(player).size();
    }

    @Test
    public void CoruscantPrivatePlatformDockingBayTransitFromHereRequiresOneForceForDarkSideAndTwoForLightSide() {
        assertEquals(1, GetForceUsedForTransit(VirtualTableScenario.DS, "trooper", false));
        assertEquals(2, GetForceUsedForTransit(VirtualTableScenario.LS, "rebel", false));
        assertEquals(1, GetForceUsedForTransit(VirtualTableScenario.LS, "rebel", true));
    }
}
