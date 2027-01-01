package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cloud City Blaster (printed) */
public class Card_5_089o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_89o"); // ?
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CloudCityBlasterPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Cloud City Blaster", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    @Test
    public void CloudCityBlasterPrintedUsesTwoForceToDeployOnWarriorAtCloudCitySite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("card")));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void CloudCityBlasterPrintedMayNotDeployElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    /** The weapon has been fired at the given target, drawing the given destiny. Boba Fett has ability 3 and armor 5. */
    private VirtualTableScenario GetFired(PhysicalCardImpl target, VirtualTableScenario scn, int... destinies) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), target);
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        int force = scn.GetLSForcePileCount();
        for (int destiny : destinies) scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void CloudCityBlasterPrintedHitsCharacterWhichMayNotSatisfyAttritionWhenDestinyExceedsAbility() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetDSCard("boba"), scn, 4);
        assertTrue(scn.GetDSCard("boba").isHit());
    }

    @Test
    public void CloudCityBlasterPrintedMissesCharacterWhenDestinyEqualsAbility() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetDSCard("boba"), scn, 3);
        assertFalse(scn.GetDSCard("boba").isHit());
    }
}
