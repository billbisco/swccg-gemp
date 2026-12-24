package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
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

public class Card_14_102_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("blaster", "1_152");
                    put("blaster2", "1_152");
                    put("blaster3", "1_152");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("drop", "14_102");
                    put("droid", "14_73");
                    put("rifle", "12_186");
                    put("trooper", "1_194");
                    put("ownRifle", "1_312");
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
    public void DropYourWeaponsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("drop").getBlueprint();

        assertEquals("Drop Your Weapons", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String TARGET = "Target opponent's weapon";
    private static final String LOSE = "Make opponent's character weapons lost";

    /** Luke and Han are armed at the same site as a battle droid; Leia is armed elsewhere. */
    private VirtualTableScenario armedRebels(boolean droidPresent) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("drop"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(droidPresent ? site : scn.GetLSStartingLocation(), scn.GetDSCard("droid"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blaster2"));
        scn.AttachCardsTo(scn.GetDSCard("droid"), scn.GetDSCard("rifle"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("ownRifle"));
        if (droidPresent) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
            scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("blaster3"));
        }
        scn.DSActivateForceCheat(5);
        scn.LSActivateForceCheat(5);
        return scn;
    }

    /** Whether a Rebel's blaster, targeted by the interrupt this battle, hits a Stormtrooper (defense value 1). */
    private boolean hits(boolean targetFiringWeapon, int destiny) {
        var scn = armedRebels(true);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        scn.DSPlayCard(scn.GetDSCard("drop"), TARGET);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("blaster"), scn.GetLSCard("blaster2")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("blaster3"), scn.GetDSCard("ownRifle"), scn.GetDSCard("rifle")));
        scn.DSChooseCard(scn.GetLSCard(targetFiringWeapon ? "blaster" : "blaster2"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("drop"));
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        scn.PrepareLSDestiny(destiny);
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        return scn.GetDSCard("trooper").isHit();
    }

    @Test
    public void DropYourWeaponsSubtractsOneFromTargetedWeaponsDestinyDraws() {
        assertFalse(hits(true, 2));
        assertTrue(hits(true, 3));
        assertTrue(hits(false, 2));
    }

    @Test
    public void DropYourWeaponsNeedsYourBattleDroidAtSameSite() {
        var scn = armedRebels(false);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("drop")));
    }

    private VirtualTableScenario darkFires(String weapon, int destiny) {
        var scn = armedRebels(true);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        scn.DSUseCardAction(scn.GetDSCard(weapon));
        scn.PrepareDSDestiny(destiny);
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassResponses("ABOUT_TO_BE_HIT");
        assertTrue(scn.GetLSCard("luke").isHit());
        scn.LSPass();
        return scn;
    }

    @Test
    public void DropYourWeaponsMakesOpponentsCharacterWeaponsAtSameSiteLostWhenBattleDroidHitsWithBlaster() {
        var scn = darkFires("rifle", 6);
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("drop"), LOSE);
        scn.DSChooseCard(scn.GetLSCard("blaster"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("blaster")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("blaster2")));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("leia"), scn.GetLSCard("blaster3")));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("trooper"), scn.GetDSCard("ownRifle")));
    }

    @Test
    public void DropYourWeaponsMayNotMakeWeaponsLostWhenAnotherCharacterHits() {
        var scn = darkFires("ownRifle", 6);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("drop"), LOSE));
    }
}
