package com.gempukku.swccgo.cards.set109.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Lando With Blaster Pistol */
public class Card_109_003_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "109_3"); // Lando With Blaster Pistol
                    put("wioslea", "1_33"); // Wioslea
                    put("luke", "1_19"); // Luke Skywalker
                    put("falcon", "1_143"); // Millennium Falcon
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("greedo", "15_164"); // Gweeta
                    put("dantooine", "1_282"); // Dantooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LandoWithBlasterPistolStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lando With Blaster Pistol", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.GAMBLER);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario GetShotAtVader(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void LandoWithBlasterPistolPermanentWeaponHitsForFreeWhenDestinyPlusOneExceedsDefenseValue() {
        var scn = GetShotAtVader(6);
        assertTrue(scn.GetDSCard("vader").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader")));
    }

    @Test
    public void LandoWithBlasterPistolPermanentWeaponMissesWhenDestinyPlusOneEqualsDefenseValue() {
        var scn = GetShotAtVader(5);
        assertFalse(scn.GetDSCard("vader").isHit());
        assertEquals(8, scn.GetForfeit(scn.GetDSCard("vader")));
    }

    @Test
    public void LandoWithBlasterPistolAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("falcon")));
    }

    private int GetDraws(boolean cloudCity, String friend) {
        var scn = GetScenario();
        scn.StartGame();
        var site = cloudCity ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetLSCard(friend), scn.GetDSCard("greedo"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void LandoWithBlasterPistolAddsBattleDestinyWithYourOtherAlienOnCloudCity() {
        assertEquals(2, GetDraws(true, "wioslea"));
    }

    @Test
    public void LandoWithBlasterPistolAddsNoBattleDestinyWithOnlyOpponentsAlien() {
        assertEquals(1, GetDraws(true, "luke"));
    }

    @Test
    public void LandoWithBlasterPistolAddsNoBattleDestinyAwayFromCloudCity() {
        assertEquals(1, GetDraws(false, "wioslea"));
    }
}
