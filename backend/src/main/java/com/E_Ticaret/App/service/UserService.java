package com.E_Ticaret.App.service;

import com.E_Ticaret.App.dto.LoginDtoIU;
import com.E_Ticaret.App.dto.UserDto;
import com.E_Ticaret.App.dto.UserDtoIU;
import com.E_Ticaret.App.entity.UserEntity;
import com.E_Ticaret.App.exception.BaseException;
import com.E_Ticaret.App.exception.MessageType;
import com.E_Ticaret.App.mapper.UserMapper;
import com.E_Ticaret.App.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserDto createUser(UserDtoIU userDtoIU){
        UserEntity userEntity = userMapper.toEntity(userDtoIU);
        userEntity.setPassword(passwordEncoder.encode(userDtoIU.getPassword())); //encode hashe cevirmeme yarıyor karşı tarafın pw yi
        UserEntity savedUser = userRepository.save(userEntity);
        return userMapper.toDto(savedUser);
    }

    public UserDto findByEmail (String email){
        UserEntity userEntity = userRepository.findByEmail(email)
                    .orElseThrow(()->new BaseException(MessageType.NO_RECORD_EXIST,email));
        return userMapper.toDto(userEntity);
    }

    //PUT işlememiz yani güncelliyoruz. burada
    public UserDto updateUser(String email,UserDtoIU userDtoIU){
        UserEntity userEntity = userRepository.findByEmail(email).orElseThrow(()-> new BaseException(MessageType.NO_RECORD_EXIST,email));
        userEntity.setUsername(userDtoIU.getUsername());
        userEntity.setEmail(userDtoIU.getEmail());
        userEntity.setPassword(passwordEncoder.encode((userDtoIU.getPassword())));
        userEntity.setTcNo(userDtoIU.getTcNo());

        UserEntity updatedUser = userRepository.save(userEntity);

        return userMapper.toDto(updatedUser);
    }
    //şimdik de delete işlemi
    public void deleteUser(String email){
        UserEntity existingUser = userRepository.findByEmail(email).orElseThrow(()-> new BaseException(MessageType.NO_RECORD_EXIST,email));
        userRepository.delete(existingUser);
    }

    public UserDto login(LoginDtoIU loginDtoIU){
        UserEntity user = userRepository.findByEmail(loginDtoIU.getEmail())
                .orElseThrow(()->new BaseException(MessageType.INVALID_CREDENTIALS));

        boolean passwordMatches = passwordEncoder.matches(loginDtoIU.getPassword(),user.getPassword());

        if (!passwordMatches){
           throw new BaseException(MessageType.INVALID_CREDENTIALS);
        }
        return userMapper.toDto(user);
    }

}
