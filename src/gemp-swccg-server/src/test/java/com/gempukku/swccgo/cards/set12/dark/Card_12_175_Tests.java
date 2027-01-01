package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_175_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("tatooine", "12_175");
                    put("dsyavin", "1_296");
                    put("vsd", "2_155");
                    put("vsd2", "2_155");
                    put("infiltrator", "12_182");
                    put("maul", "11_54");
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
    public void TatooineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tatooine").getBlueprint();

        assertEquals("Tatooine", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(7, card.getParsec());
    }

    @Test
    public void TatooineForceIconsAreCorrect() {
        var scn = GetScenario();
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        assertEquals(1, scn.GetLSIconsOnLocation(tatooine));
        assertEquals(2, scn.GetDSIconsOnLocation(tatooine));
    }

    /** Force the starship uses to move from one system to the other. */
    private int MoveCost(VirtualTableScenario scn, boolean lightSide, PhysicalCardImpl starship, PhysicalCardImpl from, PhysicalCardImpl to) {
        scn.MoveCardsToLocation(from, starship);
        if (lightSide) {
            scn.EnsureLSForcePile(4);
            scn.SkipToLSTurn(Phase.MOVE);
        } else {
            scn.EnsureDSForcePile(4);
            scn.SkipToPhase(Phase.MOVE);
        }
        int force = lightSide ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount();
        if (lightSide) scn.LSUseCardAction(starship, "Move using hyperspeed");
        else scn.DSUseCardAction(starship, "Move using hyperspeed");
        if (lightSide) scn.LSChooseCard(to);
        else scn.DSChooseCard(to);
        scn.PassAllResponses();
        assertAtLocation(to, starship);
        return force - (lightSide ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount());
    }

    private void Setup(VirtualTableScenario scn) {
        var yavin = scn.GetLSCard("yavin");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(yavin);
    }

    @Test
    public void TatooineLightSideMovementToHereUsingHyperspeedRequiresOneLessForce() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var tatooine = scn.GetDSCard("tatooine");
        //test1: Light Side
        //test2: not Dark Side
        Setup(scn);
        assertEquals(1 - 1, MoveCost(scn, true, xwing, yavin, tatooine)); //test1
        var other = GetScenario();
        Setup(other);
        assertEquals(1, MoveCost(other, false, other.GetDSCard("vsd"), other.GetLSCard("yavin"), other.GetDSCard("tatooine"))); //test2
    }

    @Test
    public void TatooineLightSideStarshipMovementFromHereRequiresOneMoreForceWhileDarkSideOccupies() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var tatooine = scn.GetDSCard("tatooine");
        var vsd = scn.GetDSCard("vsd");
        //test1: occupied by Dark Side
        //test2: not occupied
        Setup(scn);
        scn.MoveCardsToLocation(tatooine, vsd);
        assertEquals(1 + 1, MoveCost(scn, true, xwing, tatooine, yavin)); //test1
        var other = GetScenario();
        Setup(other);
        assertEquals(1, MoveCost(other, true, other.GetLSCard("xwing"), other.GetDSCard("tatooine"), other.GetLSCard("yavin"))); //test2
    }

    @Test
    public void TatooineDarkSideMovementFromHereDoesNotRequireMoreForce() {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        var tatooine = scn.GetDSCard("tatooine");
        var vsd = scn.GetDSCard("vsd");
        var vsd2 = scn.GetDSCard("vsd2");

        Setup(scn);
        scn.MoveCardsToLocation(tatooine, vsd2);
        assertEquals(1, MoveCost(scn, false, vsd, tatooine, yavin));
    }

    /** Dark Side Force drain with the starship. */
    private int DrainTotal(VirtualTableScenario scn, boolean maulHere) {
        var tatooine = scn.GetDSCard("tatooine");
        var vsd = scn.GetDSCard("vsd");
        var infiltrator = scn.GetDSCard("infiltrator");
        var maul = scn.GetDSCard("maul");
        Setup(scn);
        scn.MoveCardsToLocation(tatooine, infiltrator, vsd);
        if (maulHere) scn.BoardAsPilot(infiltrator, maul);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(tatooine);
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void TatooineDarkSideForceDrainIsPlusOneWithMaulHere() {
        var scn = GetScenario();
        //test1: Maul is here
        //test2: he is not
        assertEquals(1 + 1, DrainTotal(scn, true)); //test1
        assertEquals(1, DrainTotal(GetScenario(), false)); //test2
    }
}
