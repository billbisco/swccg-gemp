package com.gempukku.swccgo.cards.set226.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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
import static org.junit.Assert.assertFalse;

public class Card_226_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hangar", "226_16");
                    put("vos", "226_26");
                    put("trooper", "1_28");
                    put("rogue", "3_66");
                }},
                new HashMap<>() {{
                    put("inquisitor", "210_46");
                    put("vader", "1_168");
                    put("visage", "4_135");
                    put("theatre", "4_161");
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
    public void JabiimStarshipHangarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hangar").getBlueprint();

        assertEquals("Jabiim: Starship Hangar", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("hangar")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("hangar")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_26);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void JabiimStarshipHangarDarkSideDeploysGrandInquisitorHereFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        var hangar = scn.GetLSCard("hangar");
        var inquisitor = scn.GetDSCard("inquisitor");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(hangar);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.MoveCardsToTopOfDSReserveDeck(inquisitor, vader);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(hangar, "Deploy character from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(inquisitor);
        scn.PassAllResponses();
        assertAtLocation(hangar, inquisitor);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(hangar));
    }

    @Test
    public void JabiimStarshipHangarDarkSideDeploysGrandInquisitorHereFromLostPile() {
        var scn = GetScenario();
        var hangar = scn.GetLSCard("hangar");
        var inquisitor = scn.GetDSCard("inquisitor");
        scn.StartGame();
        scn.MoveLocationToTable(hangar);
        scn.MoveCardsToTopOfDSLostPile(inquisitor);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(hangar, "Deploy character from Lost Pile");
        scn.PassAllResponses();
        scn.DSChooseCard(inquisitor);
        scn.PassAllResponses();
        assertAtLocation(hangar, inquisitor);
    }

    /** What Light Side loses to Visage Of The Emperor at the end of a turn with the given character at the hangar. */
    private int LostToVisage(String name, boolean aboardEnclosedVehicle) {
        var scn = GetScenario();
        var hangar = scn.GetLSCard("hangar");
        var rogue = scn.GetLSCard("rogue");
        var visage = scn.GetDSCard("visage");
        var theatre = scn.GetDSCard("theatre");
        scn.StartGame();
        scn.MoveLocationToTable(hangar);
        scn.MoveLocationToTable(theatre);
        scn.AttachCardsTo(theatre, visage);
        if (aboardEnclosedVehicle) {
            scn.MoveCardsToLocation(hangar, rogue);
            scn.BoardAsPassenger(rogue, scn.GetLSCard(name));
        }
        else scn.MoveCardsToLocation(hangar, scn.GetLSCard(name));
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        if (scn.AwaitingLSForceLossPayment()) scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetLSLostPileCount();
    }

    @Test
    public void JabiimStarshipHangarLightSideLosesNoForceToVisageOfTheEmperorWhileJediSurvivorPresent() {
        assertEquals(0, LostToVisage("vos", false));
        assertEquals(1, LostToVisage("trooper", false));
    }

    @Test
    public void JabiimStarshipHangarJediSurvivorAboardEnclosedVehicleIsNotPresent() {
        assertEquals(1, LostToVisage("vos", true));
    }
}
