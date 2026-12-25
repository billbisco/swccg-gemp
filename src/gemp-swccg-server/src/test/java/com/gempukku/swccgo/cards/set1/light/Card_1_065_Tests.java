package com.gempukku.swccgo.cards.set1.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_065_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mods", "1_65");
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("dutch", "1_8");
                    put("hope", "5_86");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DSStartingLocation("1_282"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SpecialModificationsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mods").getBlueprint();

        assertEquals("Special Modifications", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SpecialModificationsCostsOneForceAndAddsTwoToManeuverOfYourStarship() {
        var scn = GetScenario();
        var mods = scn.GetLSCard("mods");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, xwing, tie);
        scn.MoveCardsToLSHand(mods);
        float maneuver = scn.GetManeuver(xwing);
        float power = scn.GetPower(xwing);
        float forfeit = scn.GetForfeit(xwing);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(mods);
        assertTrue(scn.LSHasCardChoiceAvailable(xwing));
        assertFalse(scn.LSHasCardChoiceAvailable(tie));
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(xwing, mods));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(maneuver + 2, scn.GetManeuver(xwing), scn.epsilon);
        assertEquals(power, scn.GetPower(xwing), scn.epsilon);
        assertEquals(forfeit, scn.GetForfeit(xwing), scn.epsilon);
    }

    @Test
    public void SpecialModificationsAddsTwoToArmor() {
        var scn = GetScenario();
        var mods = scn.GetLSCard("mods");
        var hope = scn.GetLSCard("hope");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, hope);
        assertEquals(4, scn.GetArmor(hope), scn.epsilon);
        scn.AttachCardsTo(hope, mods);
        assertEquals(6, scn.GetArmor(hope), scn.epsilon);
    }

    @Test
    public void SpecialModificationsAddsPowerAndForfeitOnFalconOnlyWithHanLandoOrChewiePiloting() {
        var scn = GetScenario();
        var mods = scn.GetLSCard("mods");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var dutch = scn.GetLSCard("dutch");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, falcon);
        scn.BoardAsPilot(falcon, dutch);
        scn.AttachCardsTo(falcon, mods);
        assertEquals(6, scn.GetManeuver(falcon), scn.epsilon);
        assertEquals(7, scn.GetForfeit(falcon), scn.epsilon);
        float powerWithDutch = scn.GetPower(falcon);
        scn.BoardAsPassenger(falcon, han);
        assertEquals(powerWithDutch, scn.GetPower(falcon), scn.epsilon);
        scn.MoveCardsToTopOfOwnLostPile(han);

        scn.BoardAsPilot(falcon, han);
        assertEquals(9, scn.GetForfeit(falcon), scn.epsilon);
        scn.MoveCardsToTopOfOwnLostPile(mods);
        float powerWithoutMods = scn.GetPower(falcon);
        scn.AttachCardsTo(falcon, mods);
        assertEquals(powerWithoutMods + 2, scn.GetPower(falcon), scn.epsilon);
    }
}
