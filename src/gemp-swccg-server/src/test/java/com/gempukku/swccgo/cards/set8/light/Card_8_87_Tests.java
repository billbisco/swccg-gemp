package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_8_87_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bow1", "8_87");
                    put("bow2", "8_87");
                    put("bow3", "8_87");
                    put("ewok1", "8_13");
                    put("ewok2", "8_13");
                    put("ewok3", "8_12");
                    put("luke", "1_19");
                    put("village", "8_74");
                }},
                new HashMap<>() {{
                    put("scout", "8_171");
                    put("warrior", "1_194");
                    put("tarkin", "1_179");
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
    public void EwokBowStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bow1").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.EWOK_WEAPON);
        }});
    }

    @Test
    public void EwokBowDeploysOnYourEwokForOneForce() {
        var scn = GetScenario();
        var bow1 = scn.GetLSCard("bow1");
        var ewok1 = scn.GetLSCard("ewok1");
        var luke = scn.GetLSCard("luke");
        var village = scn.GetLSCard("village");

        scn.StartGame();
        scn.MoveLocationToTable(village);
        scn.MoveCardsToLocation(village, ewok1, luke);
        scn.MoveCardsToLSHand(bow1);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(bow1);
        assertTrue(scn.LSHasCardChoiceAvailable(ewok1));
        assertFalse(scn.LSHasCardChoiceAvailable(luke));
        scn.LSChooseCard(ewok1);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(ewok1, bow1));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    /** Ewok Tribesman fires at Grand Moff Tarkin (defense value 3) and draws the given destiny. */
    private void FireBowAtTarkin(VirtualTableScenario scn, int destiny) {
        var bow1 = scn.GetLSCard("bow1");
        var ewok1 = scn.GetLSCard("ewok1");
        var village = scn.GetLSCard("village");
        var tarkin = scn.GetDSCard("tarkin");
        scn.AttachCardsTo(ewok1, bow1);
        scn.MoveCardsToLocation(village, tarkin);
        scn.LSStartBattleAndSkipToWeaponsSegment(village);
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(bow1, "Fire");
        scn.LSChooseCard(tarkin);
        scn.PassForceUseResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.PassWeaponFireWithDestinyDraw();
    }

    @Test
    public void EwokBowHitsWhenDestinyExceedsDefenseValue() {
        var scn = GetScenario();
        var ewok1 = scn.GetLSCard("ewok1");
        var village = scn.GetLSCard("village");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveLocationToTable(village);
        scn.MoveCardsToLocation(village, ewok1);
        FireBowAtTarkin(scn, 4);
        assertTrue(tarkin.isHit());
    }

    @Test
    public void EwokBowMissesWhenDestinyEqualsDefenseValue() {
        var scn = GetScenario();
        //test1: an Ewok without a bow and one with a bow at another site add nothing
        var bow3 = scn.GetLSCard("bow3");
        var ewok1 = scn.GetLSCard("ewok1");
        var ewok2 = scn.GetLSCard("ewok2");
        var ewok3 = scn.GetLSCard("ewok3");
        var village = scn.GetLSCard("village");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveLocationToTable(village);
        scn.MoveCardsToLocation(village, ewok1, ewok2);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ewok3);
        scn.AttachCardsTo(ewok3, bow3);
        FireBowAtTarkin(scn, 3);
        assertFalse(tarkin.isHit()); //test1
    }

    @Test
    public void EwokBowAddsOneForEachOtherEwokPresentArmedWithEwokBow() {
        var scn = GetScenario();
        //test1: 2 + 2 exceeds 3
        var bow2 = scn.GetLSCard("bow2");
        var bow3 = scn.GetLSCard("bow3");
        var ewok1 = scn.GetLSCard("ewok1");
        var ewok2 = scn.GetLSCard("ewok2");
        var ewok3 = scn.GetLSCard("ewok3");
        var village = scn.GetLSCard("village");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveLocationToTable(village);
        scn.MoveCardsToLocation(village, ewok1, ewok2, ewok3);
        scn.AttachCardsTo(ewok2, bow2);
        scn.AttachCardsTo(ewok3, bow3);
        FireBowAtTarkin(scn, 2);
        assertTrue(tarkin.isHit()); //test1
    }

    @Test
    public void EwokBowAddsOnlyOneForOneOtherArmedEwok() {
        var scn = GetScenario();
        //test1: 2 + 1 does not exceed 3
        var bow2 = scn.GetLSCard("bow2");
        var ewok1 = scn.GetLSCard("ewok1");
        var ewok2 = scn.GetLSCard("ewok2");
        var village = scn.GetLSCard("village");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveLocationToTable(village);
        scn.MoveCardsToLocation(village, ewok1, ewok2);
        scn.AttachCardsTo(ewok2, bow2);
        FireBowAtTarkin(scn, 2);
        assertFalse(tarkin.isHit()); //test1
    }

    @Test
    public void EwokBowCannotTargetVehicle() {
        var scn = GetScenario();
        var bow1 = scn.GetLSCard("bow1");
        var ewok1 = scn.GetLSCard("ewok1");
        var village = scn.GetLSCard("village");
        var scout = scn.GetDSCard("scout");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveLocationToTable(village);
        scn.MoveCardsToLocation(village, ewok1, warrior, scout);
        scn.AttachCardsTo(ewok1, bow1);
        scn.LSStartBattleAndSkipToWeaponsSegment(village);
        scn.LSUseCardAction(bow1, "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(warrior));
        assertFalse(scn.LSHasCardChoiceAvailable(scout));
    }
}
