package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.MovementDirection;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Desert */
public class Card_7_119_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_119"); // Desert
                    put("jawa", "1_12"); // Jawa
                    put("whirl", "6_57"); // Sandwhirl
                    put("luke", "1_19"); // Luke Skywalker
                    put("clearing", "8_74"); // Endor: Great Forest
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                    put("jawa", "1_182"); // Jawa
                    put("camp", "1_292"); // Tatooine: Jawa Camp
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_295"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DesertStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Desert", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DESERT);
        }});
    }

    @Test
    public void DesertHasTheseForceIcons() {
        var scn = GetScenario();
        var location = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(location);
        assertEquals(1, scn.GetLSIconsOnLocation(location));
        assertEquals(1, scn.GetDSIconsOnLocation(location));
    }

    /** Desert is on table as a site of this planet; Mos Eisley and Cloud City: Chasm Walkway are the starting locations. */
    private VirtualTableScenario GetScenarioWithDesertOn(String system) {
        var scn = GetScenario();
        var desert = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("clearing"));
        for (var placement : scn.gameState().getLocationPlacement(scn.game(), desert, null, null)) {
            if (system.equals(placement.getParentSystem())) {
                scn.MoveLocationToTable(desert, placement);
                break;
            }
        }
        assertInZone(Zone.LOCATIONS, desert);
        return scn;
    }

    @Test
    public void DesertMayNotDeployToThesePlanets() {
        for (var system : java.util.List.of(Title.Bespin, Title.Coruscant, Title.Dagobah, Title.Hoth, Title.Kessel, Title.Naboo))
            assertTrue(system, GetScenario().GetLSCard("card").getBlueprint().mayNotBePartOfSystem(null, system));
        assertFalse(GetScenario().GetLSCard("card").getBlueprint().mayNotBePartOfSystem(null, Title.Tatooine));

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("clearing"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetLSCard("clearing")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void DesertYourJawasMayDeployHereEvenWhenNotOnTatooine() {
        var scn = GetScenarioWithDesertOn(Title.Endor);
        scn.MoveCardsToLSHand(scn.GetLSCard("jawa"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("jawa"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("card")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("clearing")));
    }

    @Test
    public void DesertOpponentsJawasMayNotDeployHereWhenNotOnTatooine() {
        var scn = GetScenarioWithDesertOn(Title.Endor);
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveCardsToDSHand(scn.GetDSCard("jawa"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("jawa"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("camp")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("card")));
    }

    /** Tarkin and Motti (total ability 5), and Luke, draw a destiny of 4 for battle at Desert or at Mos Eisley. */
    private int GetTotalBattleDestiny(boolean atDesert, boolean dark) {
        var scn = GetScenarioWithDesertOn(Title.Tatooine);
        var site = atDesert ? scn.GetLSCard("card") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("tarkin"), scn.GetDSCard("motti"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.PrepareDSDestiny(4);
        scn.PrepareLSDestiny(4);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        return dark ? scn.GetDSTotalDestiny() : scn.GetLSTotalDestiny();
    }

    @Test
    public void DesertEachDarkSideBattleDestinyDrawIsMinusOneHere() {
        assertEquals(4, GetTotalBattleDestiny(false, true));
        assertEquals(4 - 1, GetTotalBattleDestiny(true, true));
        assertEquals(4, GetTotalBattleDestiny(true, false));
    }

    private boolean MaySandwhirlMoveFromDesertOn(String system) {
        var scn = GetScenarioWithDesertOn(system);
        var whirl = scn.GetLSCard("whirl");
        scn.AttachCardsTo(scn.GetLSCard("card"), whirl);
        whirl.setMovementDirection(MovementDirection.LEFT);
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn.LSCardActionAvailable(whirl, "Move to next site");
    }

    @Test
    public void DesertSandwhirlHereMovesOnlyIfOnTatooine() {
        assertTrue(MaySandwhirlMoveFromDesertOn(Title.Tatooine));
        assertFalse(MaySandwhirlMoveFromDesertOn(Title.Endor));
    }
}
