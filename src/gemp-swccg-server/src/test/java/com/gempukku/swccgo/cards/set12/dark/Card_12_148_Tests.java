package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

/** Imperial Artillery */
public class Card_12_148_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("sense", "1_109"); // Sense
                }},
                new HashMap<>() {{
                    put("card", "12_148"); // Imperial Artillery
                    put("blaster", "1_317"); // Imperial Blaster
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("vader", "1_168"); // Darth Vader
                    put("bobaRifle", "108_5"); // Boba Fett With Blaster Rifle
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ImperialArtilleryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Imperial Artillery", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(7, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Your character, with this weapon if any, is at your starting site, a battleground. */
    private VirtualTableScenario GetControlScenario(String character, String weapon, boolean controlled) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard(character));
        if (weapon != null)
            scn.AttachCardsTo(scn.GetDSCard(character), scn.GetDSCard(weapon));
        if (!controlled)
            scn.MoveCardsToLocation(site, scn.GetLSCard("han"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.SkipToDSTurn(Phase.CONTROL);
        return scn;
    }

    private boolean MayPlay(VirtualTableScenario scn) {
        return scn.DSCardPlayAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void ImperialArtilleryMakesOpponentLoseOneForceForAWeaponAtABattlegroundYouControl() {
        var scn = GetControlScenario("vader", "blaster", true);
        int lost = scn.GetLSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void ImperialArtilleryNeedsAWeaponOtherThanALightsaberOrPermanentWeaponWhereYouControl() {
        assertTrue(MayPlay(GetControlScenario("vader", "blaster", true)));
        assertFalse(MayPlay(GetControlScenario("vader", null, true)));
        assertFalse(MayPlay(GetControlScenario("vader", "saber", true)));
        assertFalse(MayPlay(GetControlScenario("bobaRifle", null, true)));
        assertFalse(MayPlay(GetControlScenario("vader", "blaster", false)));
    }

    @Test
    public void ImperialArtilleryFirstFunctionPlaysOnlyDuringYourControlPhase() {
        var scn = GetControlScenario("vader", "blaster", true);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(MayPlay(scn));
    }

    /** Your character fires this weapon at Han (defense value 3) in a battle. */
    private VirtualTableScenario FireAtHan(String character, String weapon, int destiny) {
        var scn = GetControlScenario(character, weapon, false);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        scn.PrepareDSDestiny(destiny);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(weapon == null ? scn.GetDSCard(character) : scn.GetDSCard(weapon), "Fire");
        scn.DSChooseCard(scn.GetLSCard("han"));
        for (int i = 0; i < 40 && !scn.AwaitingLSWeaponsSegmentActions() && !(scn.DSAnyDecisionsAvailable() && MayPlay(scn)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void ImperialArtilleryMakesOpponentLoseOneForceWhenYourWeaponHitsACharacter() {
        var scn = FireAtHan("vader", "blaster", 4);
        assertTrue(scn.GetLSCard("han").isHit());
        int lost = scn.GetLSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }

    private boolean MayRespondToHit(String character, String weapon, int destiny) {
        var scn = FireAtHan(character, weapon, destiny);
        return scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void ImperialArtilleryDoesNotRespondToAMissALightsaberOrAPermanentWeapon() {
        assertTrue(MayRespondToHit("vader", "blaster", 4));
        assertFalse(MayRespondToHit("vader", "blaster", 3));
        assertFalse(MayRespondToHit("vader", "saber", 4));
        assertFalse(MayRespondToHit("bobaRifle", null, 6));
    }
}
