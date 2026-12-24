package com.gempukku.swccgo.cards.set1111.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1111_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("advantage", "1111_1");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("saber", "9_90");
                    put("leia", "108_2");
                    put("dash", "1_11");
                    put("blaster2", "1_152");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("motti", "1_164");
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
    public void AdvantageStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("advantage").getBlueprint();

        assertEquals("Advantage", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AdvantageDeploysOnYourOccupiedBattleground() {
        var scn = GetScenario();
        var advantage = scn.GetLSCard("advantage");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToLSHand(advantage);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(advantage));
        scn.LSPlayCard(advantage);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertEquals(site, advantage.getAttachedTo());
    }

    private VirtualTableScenario Battle(String shooter, String weapon) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(shooter), scn.GetDSCard("motti"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(site, scn.GetLSCard("advantage"));
        if (weapon != null)
            scn.AttachCardsTo(scn.GetLSCard(shooter), scn.GetLSCard(weapon));
        scn.LSActivateForceCheat(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    private void Hit(VirtualTableScenario scn, String weapon, String target) {
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard(weapon), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard(target).isHit());
    }

    private void CheckOneHit(String shooter, String weapon, String fired, int change) {
        var scn = Battle(shooter, weapon);
        int power = scn.GetDSTotalPower();
        Hit(scn, fired, "motti");
        assertEquals(power + change, scn.GetDSTotalPower());
    }

    @Test
    public void AdvantageMakesOpponentsTotalPowerMinusFourWhenHitByWeapon() {
        CheckOneHit("luke", "blaster", "blaster", -4);
    }

    @Test
    public void AdvantageMakesOpponentsTotalPowerMinusTwoWhenHitByLightsaber() {
        CheckOneHit("luke", "saber", "saber", -2);
    }

    @Test
    public void AdvantageIgnoresHitByPermanentWeapon() {
        CheckOneHit("leia", null, "leia", 0);
    }

    @Test
    public void AdvantageIsCumulativeForDifferentTargetsAndEndsWithTheBattle() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("dash"), scn.GetDSCard("motti"), scn.GetDSCard("trooper"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(site, scn.GetLSCard("advantage"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetLSCard("dash"), scn.GetLSCard("blaster2"));
        scn.LSActivateForceCheat(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        int power = scn.GetDSTotalPower();
        Hit(scn, "blaster", "motti");
        scn.DSPass();
        Hit(scn, "blaster2", "trooper");
        assertEquals(power - 8, scn.GetDSTotalPower());
    }

    @Test
    public void AdvantageCountsTheSameTargetOnlyOnce() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("dash"), scn.GetDSCard("motti"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(site, scn.GetLSCard("advantage"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetLSCard("dash"), scn.GetLSCard("blaster2"));
        scn.LSActivateForceCheat(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        int power = scn.GetDSTotalPower();
        Hit(scn, "blaster", "motti");
        scn.DSPass();
        Hit(scn, "blaster2", "motti");
        assertEquals(power - 4, scn.GetDSTotalPower());
    }

    @Test
    public void AdvantageMayNotDeployWhereOnlyOpponentIsPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("advantage"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("advantage")));
    }
}
