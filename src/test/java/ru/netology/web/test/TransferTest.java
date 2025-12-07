package ru.netology.web.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.netology.web.data.DataHelper;
import ru.netology.web.page.Dashboard;
import ru.netology.web.page.Login;
import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.netology.web.data.DataHelper.*;
import static ru.netology.web.data.DataHelper.generateValidAmount;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class TransferTest {
    Dashboard dashboard;
    CardInfo firstCardInfo;
    CardInfo secondCardInfo;
    int firstCardBalance;
    int secondCardBalance;

    @BeforeEach
    void setup() {
        var login = open("http://localhost:9999", Login.class);
        var authInfo = DataHelper.getAuthInfo();
        var verification = login.validLogin(authInfo);
        var verificationCode = DataHelper.getVerificationCode();
        dashboard = verification.validVerify(verificationCode);
        firstCardInfo = DataHelper.getFirstCardInfo();
        secondCardInfo = DataHelper.getSecondCardInfo();
        firstCardBalance = dashboard.getCardBalance(firstCardInfo);
        secondCardBalance = dashboard.getCardBalance(secondCardInfo);
    }

    @Test
    void shouldTransferFromFirstToSecond() {
        var amount = generateValidAmount(firstCardBalance);
        var expectedBalanceFirsCard = firstCardBalance - amount;
        var expectedBalanceSecondCard = secondCardBalance + amount;
        var transfer = dashboard.selectCardToTransfer(secondCardInfo);
        dashboard = transfer.makeValidTransfer(String.valueOf(amount), firstCardInfo);
        dashboard.reloadDashboard();
        assertAll(
                () -> dashboard.checkCardBalance(firstCardInfo, expectedBalanceFirsCard),
                () -> dashboard.checkCardBalance(secondCardInfo, expectedBalanceSecondCard)
        );
    }

    @Test
    void shouldGetErrorMessageIfNotEnough() {
        var amount = generateInvalidAmount(secondCardBalance);
        var transfer = dashboard.selectCardToTransfer(firstCardInfo);
        transfer.makeTransfer(String.valueOf(amount), secondCardInfo);
        assertAll(
                () -> transfer.findErrorMessage("Недостаточно средств для перевода"),
                () -> dashboard.reloadDashboard(),
                () -> dashboard.checkCardBalance(firstCardInfo, firstCardBalance),
                () -> dashboard.checkCardBalance(secondCardInfo, secondCardBalance)
        );
    }
    @Test
    void shouldGetErrorMessageIfTransferToSameCard() {
        var amount = generateValidAmount(firstCardBalance);
        var transfer = dashboard.selectCardToTransfer(firstCardInfo);
        transfer.makeTransfer(String.valueOf(amount), firstCardInfo);
        transfer.findErrorMessage("Нельзя перевести средства на ту же карту");
    }

    @Test
    void shouldGetErrorMessageIfAmountZero() {
        var transfer = dashboard.selectCardToTransfer(secondCardInfo);
        transfer.makeTransfer("0", firstCardInfo);
        transfer.findErrorMessage("Сумма перевода должна быть больше 0");
    }
}

