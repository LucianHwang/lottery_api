package com.lottomate.lottonumber;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;

/**
 * 로또 용지의 QR에 적힌 내용. 형식은 docs/api-draft.md의 "QR 번호 등록"에 있다.
 *
 * @param games 산 게임의 번호 6개. 용지에 적힌 순서(A~E)이고 비어 있지 않다.
 * @param hash 같은 용지인지 비교하는 값
 */
record LottoTicket(int drawNo, List<List<Integer>> games, String hash) {

    private static final String HOST = "dhlottery.co.kr";
    private static final int DRAW_NO_LENGTH = 4;
    private static final int GAME_COUNT = 5;
    /** 구분 글자 1개와 번호 12자리 */
    private static final int GAME_LENGTH = 13;
    /** 회차, 게임 5칸, 용지 정보로 보이는 숫자 */
    private static final Pattern FORMAT = Pattern.compile("\\d{4}([msqn]\\d{12}){5}(\\d{10}|\\d{18})");
    /** 사지 않은 칸의 구분 글자 */
    private static final char EMPTY_GAME = 'n';

    /** QR에 적힌 주소를 해석한다. 주소를 호출하지는 않는다. */
    static LottoTicket parse(String qrText) {
        String value = valueOf(qrText);
        if (!FORMAT.matcher(value).matches()) {
            throw invalid();
        }
        List<List<Integer>> games = new ArrayList<>();
        for (int i = 0; i < GAME_COUNT; i++) {
            int start = DRAW_NO_LENGTH + i * GAME_LENGTH;
            // 사지 않은 칸의 숫자는 번호가 아니므로 확인하지 않는다.
            if (value.charAt(start) != EMPTY_GAME) {
                games.add(numbersOf(value.substring(start + 1, start + GAME_LENGTH)));
            }
        }
        if (games.isEmpty()) {
            throw invalid();
        }
        return new LottoTicket(Integer.parseInt(value.substring(0, DRAW_NO_LENGTH)), List.copyOf(games), sha256(value));
    }

    /** 주소의 {@code v} 값 */
    private static String valueOf(String qrText) {
        URI uri;
        try {
            uri = new URI(qrText.strip());
        } catch (URISyntaxException ex) {
            throw invalid();
        }
        String host = uri.getHost();
        if (host == null || uri.getQuery() == null || !(host.equals(HOST) || host.endsWith("." + HOST))) {
            throw invalid();
        }
        return Stream.of(uri.getQuery().split("&"))
                .filter(parameter -> parameter.startsWith("v="))
                .map(parameter -> parameter.substring(2))
                .findFirst()
                .orElseThrow(LottoTicket::invalid);
    }

    private static List<Integer> numbersOf(String digits) {
        List<Integer> numbers = IntStream.range(0, 6)
                .mapToObj(i -> Integer.valueOf(digits.substring(i * 2, i * 2 + 2)))
                .toList();
        if (numbers.stream().anyMatch(number -> number < 1 || number > 45) || numbers.stream().distinct().count() != 6) {
            throw invalid();
        }
        return numbers;
    }

    private static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static BusinessException invalid() {
        return new BusinessException(ErrorCode.LOTTO_QR_INVALID);
    }
}
